package com.pegdesk.android.repository.com.pegdesk.android.views.payroll

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.alamkanak.weekview.WeekViewEntity
import com.alamkanak.weekview.jsr310.firstVisibleDateAsLocalDate
import com.jakewharton.threetenabp.AndroidThreeTen
import com.kizitonwose.calendar.core.WeekDay
import com.kizitonwose.calendar.core.firstDayOfWeekFromLocale
import com.kizitonwose.calendar.view.ViewContainer
import com.kizitonwose.calendar.view.WeekDayBinder
import com.pegdesk.android.*
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityPayrollCalendarViewBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.helpers.DateHelper.logSpecificTimeForTimezone
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.AvailabilityAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.WeekViewPagingAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AvailableSlotsData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.MyEvent
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ScheduleTaskViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase.FrontlineUsersActivity
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.displayText
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.qrflow.FrontLineActivity
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.*

class PayrollCalendarViewNewActivity : MyAppCompatActivity() {
    private var frontLineId: String? = null

    private var startDate: Date? = null

    private var endDate: Date? = null
    private var calendarCurrentDate: String? = null
    private var currentDay: String? = null

    private var formatedStartTime: String? = null

    private var formatedEndTime: String? = null

    private var userTimeZone: String? = null

    private var adapter= WeekViewPagingAdapter(
            loadMoreHandler = this::onLoadMore,
            rangeChangeHandler = this::onRangeChanged
        )



    private val availabilityAdapter by lazy {
        AvailabilityAdapter(this, ArrayList())
    }

    private var availabilityList = listOf<String>("Add Availability", "Override Availability")

    protected val scheduleViewModel: ScheduleTaskViewModel by lazy {
        ViewModelProvider(this).get(ScheduleTaskViewModel::class.java)
    }

    private var selectedDate = LocalDate.now()
    private val dateFormatter = DateTimeFormatter.ofPattern("dd")


    private lateinit var binding: ActivityPayrollCalendarViewBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        AndroidThreeTen.init(this)

        super.onCreate(savedInstanceState)
        binding = ActivityPayrollCalendarViewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(scheduleViewModel)
        initViews()
    }

    fun initViews() {

        var userDetails = PegDeskApp.getLoggedInUser(this)

        userTimeZone = TimeZoneType.from(userDetails?.timezone ?: "").zoneId
        
        
        var userTimeZone = PegDeskApp.getLoggedInUser(this)
        PegLog.d(TAG, "TimeZone " + userTimeZone?.timezone)
        val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "").zoneId
        
        calendarCurrentDate = binding.weekView.firstVisibleDateAsLocalDate.toString()
        currentDay = DateHelper.getCurrentDayInFullText(calendarCurrentDate ?: "")
        PegLog.d(TAG, "CurrentDay $currentDay")
        val localDate = LocalDate.now()
        binding.selectedDateTv.text = DateHelper.getMonthinTextCalendarView(localDate.toString())

        PegLog.i("TAG", "shift calendar role..." + PegDeskApp.getLoggedInUser(this)?.role)

        if (PegDeskApp.getLoggedInUser(this)?.role?.equals("frontline") == true) {

            binding.calendarToolbar.toolbarTitle.text = "My Availability Calendar"

        } else {

            binding.calendarToolbar.toolbarTitle.text = getString(R.string.availability_calendar_view)

        }


        binding.calendarToolbar.imgClose.setOnClickListener {


            if (PegDeskApp.getLoggedInUser(applicationContext)?.role?.equals("superadmin") == true){

                val intent = Intent(this, FrontlineUsersActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)

            } else if (PegDeskApp.getLoggedInUser(applicationContext)?.role?.equals("admin") == true){

                val intent = Intent(this, FrontlineUsersActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)

            } else {

                val intent = Intent(this, FrontLineActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)

            }
        }
        binding.calendarToolbar.imgAdd.setOnClickListener {
            val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_layout, null)
            val customDialog = AlertDialog.Builder(this)
                .setView(dialogView)
                .create()

            dialogView.findViewById<TextView>(R.id.btnAddAvailability).setOnClickListener {
                // Handle the "Add Availability" action
                val intent = Intent(this, AddAvailabilityNew::class.java)
                intent.putExtra(PegDeskExtraIntent.SUPER_FRONTLINE_ID, frontLineId.toString())
                startActivity(intent)
                customDialog.dismiss()
            }

            dialogView.findViewById<TextView>(R.id.btnOverrideAvailability).setOnClickListener {
                // Handle the "OverRide Availability" action
                val intent = Intent(this, OverrideAvailabilityActivity::class.java)
                intent.putExtra(PegDeskExtraIntent.SUPER_FRONTLINE_ID, frontLineId.toString())
                startActivity(intent)
                customDialog.dismiss()
            }

            dialogView.findViewById<TextView>(R.id.btnCancel).setOnClickListener {
                // User cancelled the dialog
                customDialog.dismiss()
            }

            customDialog.show()
        }



        binding.addAvailabilityTV.setAdapter(availabilityAdapter)
        availabilityAdapter.updateList(availabilityList)

        binding.weekView.adapter = adapter


        binding.addAvailabilityTV.setOnClickListener {
            binding.addAvailabilityTV.showDropDown()
        }

        binding.addAvailabilityTV.onTextChanged {
            availabilityAdapter.filter.filter(it)
        }
        binding.addAvailabilityTV.setOnItemClickListener { parent, view, position, id ->
            val availability = availabilityAdapter.getItemAt(position)
            if (availability.equals("Add Availability")) {
                val intent = Intent(this, AddAvailabilityNew::class.java)
                startActivity(intent)
            } else {
                val intent = Intent(this, OverrideAvailabilityActivity::class.java)
                startActivity(intent)
            }
        }

        binding.fromDateTV.setOnClickListener {
            val date = binding.fromDateTV.text.toString().getDateFromMonthFirst()
            showStartDatePicker(date)

        }

        binding.toDateTV.setOnClickListener {
            val date = binding.toDateTV.text.toString().getDateFromMonthFirst()
            showEndDatePicker(date)

        }

        val combinedDateTimeObject = ZonedDateTime.now(ZoneId.of("UTC"))

        formatedStartTime = logSpecificTimeForTimezone(timeZoneCode.toString(), combinedDateTimeObject)

        formatedEndTime = DateHelper.subtractOneMinute(formatedStartTime.toString())

        Log.d("message", "Time for timezone $formatedStartTime")

        Log.d("message", "Time for End timezone $formatedEndTime")


        frontLineId = intent.getStringExtra(PegDeskExtraIntent.FRONTLINE_ID)
        getAvailabilityDetails(
            DateHelper.getOnlyCurrentDate() + "T" + formatedStartTime,
            DateHelper.getAvailablityDateNew()+ "T" + formatedEndTime,
            frontLineId ?: "", timeZoneCode
        )

        getAvailabilityDetails(
            DateHelper.getOnlyCurrentDate() + "T" + formatedStartTime,
            DateHelper.getAvailablityDateNew()+ "T" + formatedEndTime,
            frontLineId ?: "", timeZoneCode
        )

        class DayViewContainer(view: View) : ViewContainer(view) {
            val exSevenDateText = view.findViewById<TextView>(R.id.exSevenDateText)
            val exSevenDayText = view.findViewById<TextView>(R.id.exSevenDayText)
            val exSevenSelectedView = view.findViewById<View>(R.id.exSevenSelectedView)

            lateinit var day: WeekDay

            init {
                view.setOnClickListener {
                    if (selectedDate != day.date) {
                        val oldDate = selectedDate
                        selectedDate = day.date

                        val calendarSelectedDate = Calendar.getInstance()
                        calendarSelectedDate.time = Date.from(selectedDate.atStartOfDay(ZoneId.systemDefault()).toInstant())

                        binding.weekView.scrollToDate(calendarSelectedDate)

                        adapter.onRangeChanged(selectedDate, day.date)


                        binding.calendarView.notifyDateChanged(day.date)

                         adapter.onRangeChanged(selectedDate,day.date)
                       // adapter.onLoadMore(selectedDate, day.date)
                     //   currentDay = selectedDate.dayOfWeek.toString()

/*
                        getAvailabilityDetails(
                            selectedDate.toString(),
                            selectedDate.toString(),
                            frontLineId ?: ""
                        )
*/
                      //  calendarCurrentDate = selectedDate.toString()

                        binding.selectedDateTv.setText(""+selectedDate.month + " " + selectedDate.dayOfMonth + "," + selectedDate.year)
                       // selectedDateTv.setText(selectedDate.dayOfWeek.toString() + "," + selectedDate.month + " " + selectedDate.dayOfMonth + "," + selectedDate.year)
                        oldDate?.let {
                           // calendarView.notifyDateChanged(oldDate)
                            val calendarOldDate = Calendar.getInstance()
                            calendarOldDate.time = Date.from(oldDate.atStartOfDay(ZoneId.systemDefault()).toInstant())
                            binding.calendarView.notifyDateChanged(oldDate)
                        }
                    }
                }
            }

            @RequiresApi(Build.VERSION_CODES.M)
            fun bind(day: WeekDay) {
                this.day = day
                exSevenDateText.text = dateFormatter.format(day.date)
                exSevenDayText.text = day.date.dayOfWeek.displayText()

                val colorRes = if (day.date == selectedDate) {
                    R.color.purple_700
                } else {
                    R.color.primary
                }
                exSevenDateText.setTextColor(view.context.getColor(colorRes))
                exSevenSelectedView.isVisible = day.date == selectedDate
            }
        }

        binding.calendarView.dayBinder = object : WeekDayBinder<DayViewContainer> {
            override fun create(view: View) = DayViewContainer(view)

            @RequiresApi(Build.VERSION_CODES.M)
            override fun bind(container: DayViewContainer, data: WeekDay) = container.bind(data)
        }


        binding.calendarView.weekScrollListener = { weekDays ->
           // tv_date_month.text = getWeekPageTitle(weekDays)
            val firstDate = weekDays.days.first().date
            val lastDate = weekDays.days.last().date
         /*   getAvailabilityDetails(
                firstDate.toString(),
                lastDate.toString(),
                frontLineId ?: ""
            )*/
           // tv_date_month.text = firstDate.toString()+" "+lastDate.toString()
        }

        val currentMonth = YearMonth.now()
        binding.calendarView.setup(
            currentMonth.minusMonths(1).atDay(1),
            currentMonth.plusMonths(11).atEndOfMonth(),
            firstDayOfWeekFromLocale()
        )
        binding.calendarView.scrollToDate(selectedDate)
    }

    private fun onLoadMore(startDate: LocalDate, endDate: LocalDate) {
        /*   getAvailabilityDetails(
               startDate.toString(),
               endDate.toString(),
               frontLineId ?: ""
           )*/

    }

    private fun onRangeChanged(startDate: LocalDate, endDate: LocalDate) {
        val dimColor = ContextCompat.getColor(this, R.color.dim_color)
        val blackColor = ContextCompat.getColor(this, R.color.black)

        val style = WeekViewEntity.Style.Builder()
            .setTextColor(blackColor)
            .setBackgroundColor(dimColor)
            .build()

        WeekViewEntity.Event.Builder(this).setId(1).setTitle("Event")
            .setStartTime(Calendar.getInstance())
            .setEndTime(Calendar.getInstance().apply { add(Calendar.HOUR, 2) })
            .setStyle(style).build()

        val rangeDateText = buildDateRangeText(startDate, endDate)
        calendarCurrentDate = startDate.toString()

        PegLog.d(TAG, "StartDate " + startDate.toString())
        // currentDay =DateHelper.getCurrentDayInFullText(startDate.toString()?:"")

        getAvailabilityDetails(startDate.toString()+ "T" + formatedStartTime, DateHelper.addOneDayToDate(endDate.toString())+ "T" + formatedEndTime, frontLineId ?: "", userTimeZone.toString())
        PegLog.d(TAG, "RangeDate $rangeDateText")
        binding.selectedDateTv.text = buildDateRangeText(startDate, endDate)
        currentDay = DateHelper.getCurrentDayInFullText(calendarCurrentDate ?: "")
        PegLog.d(TAG, "GetText " + currentDay)

    }


    fun getAvailabilityDetails(fromDate: String, toDate: String, frontLineId: String, timezone: String) {

        adapter.submitList(emptyList())
        binding.weekView.adapter=adapter
        scheduleViewModel.getAvailabilityDetailsNew(fromDate, toDate, frontLineId, timezone)
        showProgress()

    }

    override fun initObservers() {
        scheduleViewModel.getAvailabilityDetailsNewLiveData.observe(this, androidx.lifecycle.Observer {

            if (it != null) {
                hideProgress()

                val events = mutableListOf<MyEvent>()

                when (it.data.size) {
                    1 -> {
                        processAvailablityDetail(it.data[0], events)
                    }
                    2 -> {
                        processAvailablityDetail(it.data[0], events)
                        processAvailablityDetailSecond(it.data[1], events)
                    }
                    3 -> {
                        processAvailablityDetail(it.data[0], events)
                        processAvailablityDetailSecond(it.data[1], events)
                        processAvailablityDetailThird(it.data[2], events)
                    }
                    else -> {
                        Log.d("message", "Unexpected list size: ${it.data.size}")
                    }
                }

                if (events.isNotEmpty()) {
                    adapter.submitList(events)
                } else {
                    Log.d("message", "No valid events to display")
                }
            }

            if (it?.success == true) {

            }
        })
    }

    private fun processAvailablityDetail(it: AvailableSlotsData, events: MutableList<MyEvent>) {

        hideProgress()

        PegLog.d(TAG, "Availability Details $it")
        if (it!= null) {
            var availabilityStartDate: String? = null
            var availabilityEndDate: String? = null
            var availabilityId: Long? = null
            var availabilityDay: String? = null
            var availabilityStartTime: String? = null
            var availabilityEndTime: String? = null
            hideProgress()

            for (i in it.slots.indices) {

                if (it.slots.get(i).start != null && it.slots.get(i).end != null
                ) {

                    var userTimeZone = PegDeskApp.getLoggedInUser(this)
                    PegLog.d(TAG, "TimeZone " + userTimeZone?.timezone)
                    val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")
                    PegLog.d(TAG, "TimeZoneCode $timeZoneCode")

                    val startTime = DateHelper.getTimeOnlys(it.slots.get(i).start)

                    val endTime = DateHelper.getTimeOnlys(it.slots.get(i).end)

                    PegLog.d(TAG, "NewZoneStartTime ${startTime.toUpperCase()}")
                    PegLog.d(TAG, "NewZoneEndTime ${endTime.toUpperCase()}")

                    if (it.day.equals(currentDay, true)) {

                        availabilityStartDate = it.date
                        availabilityEndDate = it.date
                        availabilityDay = it.day
                        availabilityStartTime = startTime
                        availabilityEndTime = endTime
                        availabilityId = DateHelper.generateRandomLongId()
                        PegLog.d(TAG,"Availability Id is  ${availabilityId}")

                        val id = kotlin.random.Random.nextInt(100).toLong()

                        val myEvent = MyEvent(
                            id,
                            "",
                            availabilityStartDate,
                            availabilityEndDate,
                            ContextCompat.getColor(this, R.color.availability_color),
                            availabilityDay,
                            currentDay,
                            availabilityStartTime,
                            availabilityEndTime,
                            calendarCurrentDate
                        )
                        adapter.submitList(listOf(myEvent))

                    }

                }

            }
        }

    }

    private fun processAvailablityDetailSecond(it: AvailableSlotsData, events: MutableList<MyEvent>) {

        hideProgress()

        PegLog.d(TAG, "Availability Details Second $it")
        if (it!= null) {
            var availabilityStartDate: String? = null
            var availabilityEndDate: String? = null
            var availabilityId: Long? = null
            var availabilityDay: String? = null
            var availabilityStartTime: String? = null
            var availabilityEndTime: String? = null
            hideProgress()

            for (i in it.slots.indices) {

                if (it.slots.get(i).start != null && it.slots.get(i).end != null
                ) {

                    var userTimeZone = PegDeskApp.getLoggedInUser(this)
                    PegLog.d(TAG, "TimeZone " + userTimeZone?.timezone)
                    val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")
                    PegLog.d(TAG, "TimeZoneCode $timeZoneCode")

                    val startTime = DateHelper.getTimeOnlys(it.slots.get(i).start)

                    val endTime = DateHelper.getTimeOnlys(it.slots.get(i).end)

                    PegLog.d(TAG, "NewZoneStartTime ${startTime.toUpperCase()}")
                    PegLog.d(TAG, "NewZoneEndTime ${endTime.toUpperCase()}")

                    if (it.day.equals(currentDay, true)) {

                        availabilityStartDate = it.date
                        availabilityEndDate = it.date
                        availabilityDay = it.day
                        availabilityStartTime = startTime
                        availabilityEndTime = endTime
                        availabilityId = DateHelper.generateRandomLongId()
                        PegLog.d(TAG,"Availability Id is  ${availabilityId}")

                        val id = kotlin.random.Random.nextInt(100).toLong()

                        val myEvent = MyEvent(
                            id,
                            "",
                            availabilityStartDate,
                            availabilityEndDate,
                            ContextCompat.getColor(this, R.color.availability_color),
                            availabilityDay,
                            currentDay,
                            availabilityStartTime,
                            availabilityEndTime,
                            calendarCurrentDate
                        )
                        adapter.submitList(listOf(myEvent))

                    }

                }

            }
        }

    }

    private fun processAvailablityDetailThird(it: AvailableSlotsData, events: MutableList<MyEvent>) {

        hideProgress()

        PegLog.d(TAG, "Availability Details Third $it")
        if (it!= null) {
            var availabilityStartDate: String? = null
            var availabilityEndDate: String? = null
            var availabilityId: Long? = null
            var availabilityDay: String? = null
            var availabilityStartTime: String? = null
            var availabilityEndTime: String? = null
            hideProgress()

            for (i in it.slots.indices) {

                if (it.slots.get(i).start != null && it.slots.get(i).end != null
                ) {

                    var userTimeZone = PegDeskApp.getLoggedInUser(this)
                    PegLog.d(TAG, "TimeZone " + userTimeZone?.timezone)
                    val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")
                    PegLog.d(TAG, "TimeZoneCode $timeZoneCode")

                    val startTime = DateHelper.getTimeOnlys(it.slots.get(i).start)

                    val endTime = DateHelper.getTimeOnlys(it.slots.get(i).end)

                    PegLog.d(TAG, "NewZoneStartTime ${startTime.toUpperCase()}")
                    PegLog.d(TAG, "NewZoneEndTime ${endTime.toUpperCase()}")

                    if (it.day.equals(currentDay, true)) {

                        availabilityStartDate = it.date
                        availabilityEndDate = it.date
                        availabilityDay = it.day
                        availabilityStartTime = startTime
                        availabilityEndTime = endTime
                        availabilityId = DateHelper.generateRandomLongId()
                        PegLog.d(TAG,"Availability Id is  ${availabilityId}")

                        val id = kotlin.random.Random.nextInt(100).toLong()

                        val myEvent = MyEvent(
                            id,
                            "",
                            availabilityStartDate,
                            availabilityEndDate,
                            ContextCompat.getColor(this, R.color.availability_color),
                            availabilityDay,
                            currentDay,
                            availabilityStartTime,
                            availabilityEndTime,
                            calendarCurrentDate
                        )
                        adapter.submitList(listOf(myEvent))

                    }

                }

            }
        }

    }

    override fun onErrorCalled(it: ErrorModel?) {
       // showSnackbar(it?.message)
        it?.let {
            hideProgress()
        }
    }

    private fun showStartDatePicker(currentSelection: Date?) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                val selectedCalendar = Calendar.getInstance()
                selectedCalendar.set(selectedYear, selectedMonth, selectedDay)
                val selectedDate = selectedCalendar.time


                if (endDate != null && selectedDate >= endDate) {

                    Log.d("message", "my message")

                } else {
                    startDate = selectedDate

                    binding.fromDateTV.text = selectedCalendar.time.convertDateToReadableFormat()
                }
            },
            year,
            month,
            day
        )
        datePickerDialog.datePicker.minDate = calendar.timeInMillis

        if (endDate != null) {
            datePickerDialog.datePicker.maxDate = endDate!!.time
        }

        datePickerDialog.show()
    }

    private fun showEndDatePicker(currentSelection: Date?) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                val selectedCalendar = Calendar.getInstance()
                selectedCalendar.set(selectedYear, selectedMonth, selectedDay)
                endDate = selectedCalendar.time

                binding.toDateTV.text = selectedCalendar.time.convertDateToReadableFormat()
            },
            year,
            month,
            day
        )

        if (startDate != null) {
            datePickerDialog.datePicker.minDate = startDate!!.time
        }

        datePickerDialog.show()
    }

    private fun buildDateRangeText(startDate: LocalDate, endDate: LocalDate): String {

        return DateHelper.getMonthinTextCalendarView(startDate.toString())
    }


}
