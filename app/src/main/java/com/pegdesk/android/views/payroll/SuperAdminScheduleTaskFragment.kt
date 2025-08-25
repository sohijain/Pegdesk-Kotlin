package com.pegdesk.android.views.payroll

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
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.FragmentSuperAdminScheduleTaskBinding
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllScheuduleResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.Datas
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ScheduleTaskViewModel
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.BaseFragment
import com.pegdesk.android.views.payrollflow.ScheduleTaskDetails
import org.threeten.bp.LocalDate
import org.threeten.bp.format.DateTimeFormatter
import org.threeten.bp.format.DateTimeParseException
import java.util.*

class SuperAdminScheduleTaskFragment : BaseFragment() {

    private val events: ArrayList<CalendarDay> = ArrayList()
    private val superAdminScheduleList: ArrayList<AllScheuduleResponse> = ArrayList()

    // Configuration
    private val SHOW_TOAST_FOR_NON_EVENTS = true

    // Loading state management
    private var isLoading = false
    private var lastLoadedYear: Int = -1
    private var lastLoadedMonth: Int = -1

    private val viewModel: ScheduleTaskViewModel by lazy {
        ViewModelProvider(this).get(ScheduleTaskViewModel::class.java)
    }

    private var _binding: FragmentSuperAdminScheduleTaskBinding? = null
    private val binding get() = _binding!!

    companion object {
        private const val TAG = "SuperAdminScheduleTaskFragment"
        private val DATE_ONLY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSuperAdminScheduleTaskBinding.inflate(inflater, container, false)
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
        setupCalendarView()
        loadCurrentMonthData()
    }

    private fun setupCalendarView() {
        try {
            // Only allow event dates to be clickable
            binding.calendarView.setOnDateChangedListener { _, date, _ ->
                when {
                    isEventDate(date) -> {
                        handleDateSelection(date)
                    }
                    else -> {
                        // Prevent selection of non-event dates
                        binding.calendarView.setDateSelected(date, false)

                        if (SHOW_TOAST_FOR_NON_EVENTS) {
                            Toast.makeText(requireContext(), "No scheduled tasks for this date", Toast.LENGTH_SHORT).show()
                        }
                        PegLog.d(TAG, "Date $date selection prevented - no scheduled tasks")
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
        } catch (e: Exception) {
            PegLog.e(TAG, "Error setting up calendar view: ${e.message}")
        }
    }

    private fun isEventDate(calendarDay: CalendarDay): Boolean {
        return events.contains(calendarDay)
    }

    private fun handleDateSelection(selectedDate: CalendarDay) {
        try {
            val clickedLocalDate = selectedDate.date
            PegLog.d(TAG, "Selected date: $clickedLocalDate")

            // Convert to Calendar for DateHelper compatibility
            val clickedCalendar = Calendar.getInstance().apply {
                set(Calendar.YEAR, selectedDate.year)
                set(Calendar.MONTH, selectedDate.month - 1) // CalendarDay month is 1-based
                set(Calendar.DAY_OF_MONTH, selectedDate.day)
            }

            val convertToStartTime = DateHelper.getStartTime(clickedCalendar.time.toString())
            PegLog.d(TAG, "ConvertStartTime: $convertToStartTime")

            // Find and navigate to scheduled task
            superAdminScheduleList.forEach { scheduleResponse ->
                run breaking@{
                    scheduleResponse.data.forEach { scheduleData ->
                        PegLog.d(TAG, "ScheduleData: $scheduleData")

                        if (scheduleData.startDate?.contains(convertToStartTime) == true) {
                            PegLog.d(TAG, "ScheduleId: ${scheduleData.id}")
                            navigateToScheduleDetail(scheduleData)
                            return@breaking
                        }
                    }
                }
            }
        } catch (e: Exception) {
            PegLog.e(TAG, "Error handling date selection: ${e.message}")
        }
    }

    private fun navigateToScheduleDetail(scheduleData: Datas) {
        try {
            val intent = Intent(requireContext(), ScheduleTaskDetails::class.java).apply {
                putExtra(PegDeskExtraIntent.SUPER_ADMIN_SCHEDULE_ID, scheduleData.id.toString())
                putExtra(PegDeskExtraIntent.SCHEDULE_DATA, JsonUtils.toJson(scheduleData))
            }
            startActivity(intent)
        } catch (e: Exception) {
            PegLog.e(TAG, "Error navigating to schedule detail: ${e.message}")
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
            PegLog.d(TAG, "Skipping load - already loading or data already loaded")
            return
        }

        try {
            val calendar = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
            }

            val firstDate = DateHelper.getFirstDate(Calendar.MONTH, calendar)
            val lastDate = DateHelper.getLastDate(Calendar.MONTH, calendar)

            PegLog.d(TAG, "Loading data for month: $month/$year - Range: $firstDate to $lastDate")

            if (!firstDate.isNullOrEmpty() && !lastDate.isNullOrEmpty()) {
                isLoading = true
                lastLoadedYear = year
                lastLoadedMonth = month
                viewModel.getAllSchedule(firstDate, lastDate)
                showProgress()
            }
        } catch (e: Exception) {
            PegLog.e(TAG, "Error loading data for month $month/$year: ${e.message}")
            isLoading = false
        }
    }

    private fun initObservers() {
        viewModel.allScheduleLiveData.observe(viewLifecycleOwner) { response ->
            handleScheduleResponse(response)
        }
    }

    private fun handleScheduleResponse(response: AllScheuduleResponse?) {
        isLoading = false

        try {
            if (response?.success == true) {
                PegLog.d(TAG, "ScheduleSize: ${response.data}")

                clearPreviousData()
                superAdminScheduleList.add(response)

                val eventDays = processScheduleData(response.data)
                updateCalendarView(eventDays)

                PegLog.d(TAG, "Successfully loaded ${response.data.size} scheduled tasks")
            } else {
                PegLog.e(TAG, "Failed to load schedule data")
                lastLoadedYear = -1
                lastLoadedMonth = -1
            }
        } catch (e: Exception) {
            PegLog.e(TAG, "Error handling schedule response: ${e.message}")
            lastLoadedYear = -1
            lastLoadedMonth = -1
        } finally {
            hideProgress()
        }
    }

    private fun clearPreviousData() {
        try {
            events.clear()
            superAdminScheduleList.clear()
            binding.calendarView.removeDecorators()
            binding.calendarView.clearSelection()
        } catch (e: Exception) {
            PegLog.e(TAG, "Error clearing previous data: ${e.message}")
        }
    }

    private fun processScheduleData(scheduleDataList: ArrayList<Datas>): List<CalendarDay> {
        val eventDays = mutableListOf<CalendarDay>()

        try {
            scheduleDataList.forEach { scheduleData ->
                val startDate = scheduleData.startDate

                if (!startDate.isNullOrEmpty()) {
                    val onlyDate = DateHelper.getOnlyScheduleDate(startDate)
                    PegLog.d(TAG, "OnlyDate: $onlyDate")

                    val year = DateHelper.splitYears(onlyDate)
                    val month = DateHelper.splitMonths(onlyDate) - 1 // Convert to 0-based for Calendar
                    val date = DateHelper.splitDates(onlyDate)

                    PegLog.d(TAG, "Year: $year, Month: $month, Date: $date")

                    // Create CalendarDay (prolificinteractive uses 1-based months)
                    val calendarDay = CalendarDay.from(year, month + 1, date)
                    eventDays.add(calendarDay)
                    events.add(calendarDay)
                }
            }
        } catch (e: Exception) {
            PegLog.e(TAG, "Error processing schedule data: ${e.message}")
        }

        return eventDays
    }

    private fun updateCalendarView(eventDays: List<CalendarDay>) {
        try {
            if (eventDays.isNotEmpty()) {
                binding.calendarView.addDecorator(ScheduleEventDecorator(requireContext(), eventDays))

                eventDays.forEach { calendarDay ->
                    binding.calendarView.setDateSelected(calendarDay, true)
                }
            }
        } catch (e: Exception) {
            PegLog.e(TAG, "Error updating calendar view: ${e.message}")
        }
    }
}

// Event day decorator for scheduled tasks
class ScheduleEventDecorator(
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