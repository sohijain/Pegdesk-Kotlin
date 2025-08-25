package com.pegdesk.android.views.main.inspections

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.prolificinteractive.materialcalendarview.MaterialCalendarView
import com.prolificinteractive.materialcalendarview.CalendarDay
import com.prolificinteractive.materialcalendarview.DayViewDecorator
import com.prolificinteractive.materialcalendarview.DayViewFacade
import com.prolificinteractive.materialcalendarview.OnMonthChangedListener
import com.google.firebase.analytics.FirebaseAnalytics
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.FragmentInspectionScheduleBinding
import com.pegdesk.android.helpers.DateHelper.SCHEDULE_DATE_FORMAT
import com.pegdesk.android.helpers.DateHelper.getFormatFromLastDayStringDate
import com.pegdesk.android.helpers.DateHelper.getFormatFromStartDayStringDate
import com.pegdesk.android.model.response.InspectionScheduleResponse
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.InspectionsViewModel
import com.pegdesk.android.views.base.BaseFragment
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import org.threeten.bp.format.DateTimeFormatter
import org.threeten.bp.format.DateTimeParseException
import java.util.*

class InspectionScheduleFragment : BaseFragment() {

    private val events: ArrayList<CalendarDay> = ArrayList()
    private val inspectionScheduleList: ArrayList<InspectionScheduleResponse> = ArrayList()
    private lateinit var firebaseAnalytics: FirebaseAnalytics

    private val SHOW_TOAST_FOR_NON_EVENTS = true

    private var isLoading = false
    private var lastLoadedYear: Int = -1
    private var lastLoadedMonth: Int = -1

    private val viewModel: InspectionsViewModel by lazy {
        ViewModelProvider(this).get(InspectionsViewModel::class.java)
    }

    private var _binding: FragmentInspectionScheduleBinding? = null
    private val binding get() = _binding!!

    companion object {
        private const val TAG = "InspectionScheduleFragment"
        private val API_DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
        private val DATE_ONLY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInspectionScheduleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
        initObservers()
    }

    private fun initViews() {
        setupFirebaseAnalytics()
        setupCalendarView()
        loadCurrentMonthData()
    }

    private fun setupFirebaseAnalytics() {
        try {
            firebaseAnalytics = FirebaseAnalytics.getInstance(requireActivity())
            val user = PegDeskApp.getLoggedInUser(requireActivity())
            val params = Bundle().apply {
                putString("UserRole", PegDeskApp.getRole(requireContext()).toString())
                putString("SessionType", PegDeskApp.selectedSessionType.toString())
                putString("UserName", user?.fullName() ?: "Unknown")
            }
            firebaseAnalytics.logEvent("InspectionScheduleEvent", params)
            setInspectionScheduleEvent()
        } catch (e: Exception) {
            PegLog.e(TAG, "Error setting up Firebase Analytics: ${e.message}")
        }
    }

    private fun setupCalendarView() {
        binding.calendarView.setOnDateChangedListener { _, date, _ ->
            when {
                isEventDate(date) -> {
                    handleDateSelection(date)
                }
                else -> {
                    // Prevent selection of non-event dates
                    binding.calendarView.setDateSelected(date, false)

                    if (SHOW_TOAST_FOR_NON_EVENTS) {
                        Toast.makeText(requireContext(), "No events scheduled for this date", Toast.LENGTH_SHORT).show()
                    }
                    PegLog.d(TAG, "Date $date selection prevented - no events")
                }
            }
        }

        // Handle month changes
        binding.calendarView.setOnMonthChangedListener(object : OnMonthChangedListener {
            override fun onMonthChanged(widget: MaterialCalendarView?, date: CalendarDay?) {
                date?.let { calendarDay ->
                    PegLog.d(TAG, "Month changed to: ${calendarDay.month}/${calendarDay.year}")

                    if (calendarDay.year != lastLoadedYear || calendarDay.month != lastLoadedMonth) {
                        loadDataForMonth(calendarDay.year, calendarDay.month)
                    }
                }
            }
        })
    }

    private fun isEventDate(calendarDay: CalendarDay): Boolean {
        return events.contains(calendarDay)
    }

    private fun handleDateSelection(selectedDate: CalendarDay) {
        try {
            val clickedLocalDate = selectedDate.date
            PegLog.d(TAG, "Selected date: $clickedLocalDate")

            inspectionScheduleList.forEach { response ->
                response.events.forEach { event ->
                    val eventDate = parseApiDateTimeToLocalDate(event.start_time)
                    if (eventDate == clickedLocalDate) {
                        navigateToEventDetail(event, clickedLocalDate)
                        return
                    }
                }
            }
        } catch (e: Exception) {
            PegLog.e(TAG, "Error handling date selection: ${e.message}")
        }
    }

    private fun navigateToEventDetail(event: InspectionScheduleResponse.Event, selectedDate: LocalDate) {
        try {
            val intent = Intent(requireContext(), InspectionScheudleEventActivity::class.java).apply {
                putExtra(PegDeskExtraIntent.INSPECTION_SCHEDULE_ID, event.schedule_id)
                putExtra(PegDeskExtraIntent.EVENT_DATE, formatDateForTransfer(selectedDate))
                putExtra("event_id", event.id.toString())
                putExtra("start_time", event.start_time)
                putExtra("end_time", event.end_time)
                putExtra("schedule_title", event.schedule?.title ?: "")
                putExtra("account_name", event.account?.name ?: "")
            }
            startActivity(intent)
        } catch (e: Exception) {
            PegLog.e(TAG, "Error navigating to event detail: ${e.message}")
        }
    }

    private fun loadCurrentMonthData() {
        try {
            val calendar = Calendar.getInstance()
            val currentYear = calendar.get(Calendar.YEAR)
            val currentMonth = calendar.get(Calendar.MONTH) + 1
            loadDataForMonth(currentYear, currentMonth)
        } catch (e: Exception) {
            PegLog.e(TAG, "Error loading current month data: ${e.message}")
        }
    }

    private fun loadDataForMonth(year: Int, month: Int) {
        if (isLoading || (year == lastLoadedYear && month == lastLoadedMonth)) {
            return
        }

        try {
            val calendar = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
            }

            val firstDate = getFirstDate(calendar)
            val lastDate = getLastDate(calendar)

            if (!firstDate.isNullOrEmpty() && !lastDate.isNullOrEmpty()) {
                isLoading = true
                lastLoadedYear = year
                lastLoadedMonth = month
                viewModel.fetchScheduleInspections(firstDate, lastDate)
                showProgress()
            }
        } catch (e: Exception) {
            PegLog.e(TAG, "Error loading data for month $month/$year: ${e.message}")
            isLoading = false
        }
    }

    private fun initObservers() {
        viewModel.inspectionScheduleLiveData.observe(viewLifecycleOwner) { response ->
            handleInspectionScheduleResponse(response)
        }
    }

    private fun handleInspectionScheduleResponse(response: InspectionScheduleResponse?) {
        isLoading = false

        try {
            if (response?.success == true) {
                clearPreviousData()
                inspectionScheduleList.add(response)

                val eventDays = processEvents(response.events)
                updateCalendarView(eventDays)

                PegLog.d(TAG, "Successfully loaded ${response.events.size} events")
            } else {
                PegLog.e(TAG, "Failed to load inspection schedule")
                lastLoadedYear = -1
                lastLoadedMonth = -1
            }
        } catch (e: Exception) {
            PegLog.e(TAG, "Error handling response: ${e.message}")
            lastLoadedYear = -1
            lastLoadedMonth = -1
        } finally {
            hideProgress()
        }
    }

    private fun clearPreviousData() {
        try {
            events.clear()
            inspectionScheduleList.clear()
            binding.calendarView.removeDecorators()
            binding.calendarView.clearSelection()
        } catch (e: Exception) {
            PegLog.e(TAG, "Error clearing previous data: ${e.message}")
        }
    }

    private fun processEvents(eventList: List<InspectionScheduleResponse.Event>?): List<CalendarDay> {
        val eventDays = mutableListOf<CalendarDay>()

        try {
            eventList?.forEach { event ->
                parseApiDateTimeToLocalDate(event.start_time)?.let { date ->
                    val calendarDay = CalendarDay.from(date)
                    eventDays.add(calendarDay)
                    events.add(calendarDay)
                }
            }
        } catch (e: Exception) {
            PegLog.e(TAG, "Error processing events: ${e.message}")
        }

        return eventDays
    }

    private fun updateCalendarView(eventDays: List<CalendarDay>) {
        try {
            if (eventDays.isNotEmpty()) {
                binding.calendarView.addDecorator(EventDayDecorator(requireContext(), eventDays))

                eventDays.forEach { calendarDay ->
                    binding.calendarView.setDateSelected(calendarDay, true)
                }
            }
        } catch (e: Exception) {
            PegLog.e(TAG, "Error updating calendar view: ${e.message}")
        }
    }

    // Date utilities
    private fun parseApiDateTimeToLocalDate(apiDateTime: String?): LocalDate? {
        if (apiDateTime.isNullOrEmpty()) return null

        return try {
            LocalDateTime.parse(apiDateTime, API_DATETIME_FORMATTER).toLocalDate()
        } catch (e: DateTimeParseException) {
            PegLog.e(TAG, "Failed to parse API datetime: $apiDateTime")
            null
        }
    }

    private fun formatDateForTransfer(date: LocalDate): String {
        return try {
            date.format(DATE_ONLY_FORMATTER)
        } catch (e: Exception) {
            date.toString()
        }
    }

    private fun getFirstDate(cal: Calendar): String? {
        return try {
            cal.set(Calendar.DAY_OF_MONTH, cal.getActualMinimum(Calendar.DAY_OF_MONTH))
            getFormatFromStartDayStringDate(SCHEDULE_DATE_FORMAT, cal.time)
        } catch (e: Exception) {
            null
        }
    }

    private fun getLastDate(cal: Calendar): String? {
        return try {
            cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
            getFormatFromLastDayStringDate(SCHEDULE_DATE_FORMAT, cal.time)
        } catch (e: Exception) {
            null
        }
    }

    private fun setInspectionScheduleEvent() {
        try {
            val user = PegDeskApp.getLoggedInUser(requireContext())
            val inspectionScheduleProperties = com.smartlook.android.core.api.model.Properties().apply {
                putString("user_role", PegDeskApp.getRole(requireContext()).toString())
                putString("session_type", PegDeskApp.selectedSessionType.toString())
                putString("user_name", user?.fullName() ?: "Unknown")
            }
        } catch (e: Exception) {
            PegLog.e(TAG, "Error setting inspection schedule event: ${e.message}")
        }
    }
}

class EventDayDecorator(
    private val context: Context,
    private val eventDays: List<CalendarDay>
) : DayViewDecorator {

    private val drawable: Drawable? = try {
        ContextCompat.getDrawable(context, R.drawable.custom_deficiency_bg)
    } catch (e: Exception) {
        ContextCompat.getDrawable(context, R.drawable.selected_calendar_item_background)
    }

    override fun shouldDecorate(day: CalendarDay): Boolean {
        return eventDays.contains(day)
    }

    override fun decorate(view: DayViewFacade) {
        drawable?.let {
            view.setBackgroundDrawable(it)
            view.addSpan(android.text.style.StyleSpan(android.graphics.Typeface.BOLD))
        }
    }
}