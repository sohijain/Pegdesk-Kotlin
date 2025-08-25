package com.pegdesk.android.views.payroll

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.text.format.DateFormat
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.alamkanak.weekview.jsr310.firstVisibleDateAsLocalDate
import com.kizitonwose.calendar.core.WeekDay
import com.kizitonwose.calendar.core.firstDayOfWeekFromLocale
import com.kizitonwose.calendar.view.ViewContainer
import com.kizitonwose.calendar.view.WeekDayBinder
import com.pegdesk.android.*
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityShiftCalendarViewBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.helpers.DateHelper.logSpecificTimeForTimezone
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.response.ShiftDetailsData
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.AvailabilityAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.WeekViewPagingAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.MyEvent
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ScheduleTaskViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.payroll.CalendarAddShiftNewActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase.FrontlineUsersActivity
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.displayText
import com.pegdesk.android.utils.getWeekPageTitle
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.*

class ShiftCalendarViewActivity : MyAppCompatActivity() {
    private var shiftId: String? = null
    private var startDate: Date? = null

    private var endDate: Date? = null

    private var formatedStartTime: String? = null

    private var formatedEndTime: String? = null

    private var ZoneStartTime: String? = null

    private var ZoneEndTime: String? = null


    private val availabilityAdapter by lazy {
        AvailabilityAdapter(this, ArrayList())
    }

    private var shiftList = listOf<String>()
    private val dateTimeFormatterPattern = "yyyy-MM-dd'T'HH:mm:ss"

    private var calendarCurrentDate: String? = null
    private var currentDay: String? = null


    protected val scheduleViewModel: ScheduleTaskViewModel by lazy {
        ViewModelProvider(this).get(ScheduleTaskViewModel::class.java)
    }

    private var selectedDate = LocalDate.now()
    private val dateFormatter = DateTimeFormatter.ofPattern("dd")
    private val adapter: WeekViewPagingAdapter by lazy {
        WeekViewPagingAdapter(
            loadMoreHandler = this::onLoadMore,
            rangeChangeHandler = this::onRangeChanged
        )
    }
    private lateinit var binding: ActivityShiftCalendarViewBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShiftCalendarViewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(scheduleViewModel)
        initViews()
    }

    @SuppressLint("MissingInflatedId")
    private fun initViews() {

        var userTimeZone = PegDeskApp.getLoggedInUser(this)

        PegLog.d(TAG, "TimeZone " + userTimeZone?.timezone)

        val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "").zoneId

        binding.shiftCalendarToolbar.imgClose.setOnClickListener {
            if (PegDeskApp.getLoggedInUser(this)?.role?.equals("frontline") == true) {

                finish()

            } else {

                val intent = Intent(this, FrontlineUsersActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)

            }
        }


        calendarCurrentDate = binding.weekView.firstVisibleDateAsLocalDate.toString()
        currentDay = DateHelper.getCurrentDayInFullText(calendarCurrentDate ?: "")
        val localDate = LocalDate.now()
        binding.selectedDateTv.text = DateHelper.getMonthinTextCalendarView(localDate.toString())



        shiftList = listOf(getString(R.string.add_shift))
        shiftId = intent.getStringExtra(PegDeskExtraIntent.FRONTLINE_ID)

        var date: String = DateFormat.format("EEEE MMMM,dd,yyyy", Date()) as String

        binding.addShiftTV.setAdapter(availabilityAdapter)
        availabilityAdapter.updateList(shiftList)

        binding.weekView.adapter = adapter

        val combinedDateTimeObject = ZonedDateTime.now(ZoneId.of("UTC"))

        formatedStartTime =
            logSpecificTimeForTimezone(timeZoneCode.toString(), combinedDateTimeObject)

        formatedEndTime = DateHelper.subtractOneMinute(formatedStartTime.toString())

        Log.d("message", "Time for timezone $formatedStartTime")

        Log.d("message", "Time for End timezone $formatedEndTime")

//        getShiftDetails(
//            DateHelper.getTodayStartDate(),
//            DateHelper.getTodayEndDate(),
//            shiftId ?: ""
//        )

        getShiftDetails(
            DateHelper.getOnlyCurrentDate() + "T" + formatedStartTime,
            DateHelper.getAvailablityDateNew() + "T" + formatedEndTime,
            shiftId ?: ""
        )


        binding.addShiftTV.setOnClickListener {
            binding.addShiftTV.showDropDown()
        }

        binding.addShiftTV.onTextChanged {
            availabilityAdapter.filter.filter(it)
        }

        binding.addShiftTV.setOnItemClickListener { parent, view, position, id ->
            val availability = availabilityAdapter.getItemAt(position)
            if (availability.equals(getString(R.string.add_shift))) {
                val intent = Intent(this, AddShiftActivity::class.java)
                startActivity(intent)
            }
        }

        PegLog.i("TAG", "shift calendar role..." + PegDeskApp.getLoggedInUser(this)?.role)

        if (PegDeskApp.getLoggedInUser(this)?.role?.equals("frontline") == true) {

            binding.shiftCalendarToolbar.toolbarTitle.text = "My Shift Calendar"

            binding.shiftCalendarToolbar.imgAdd.visibility = View.GONE

        } else {

            binding.shiftCalendarToolbar.toolbarTitle.text = getString(R.string.shift_calendar_view)

            binding.shiftCalendarToolbar.imgAdd.visibility = View.VISIBLE

        }


        binding.shiftCalendarToolbar.imgAdd.setOnClickListener {
            val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_shift, null)
            val customDialog = AlertDialog.Builder(this)
                .setView(dialogView)
                .create()

            dialogView.findViewById<TextView>(R.id.addShiftTVButton).setOnClickListener {
                // Handle the "Add Availability" action
                val intent = Intent(this, CalendarAddShiftNewActivity::class.java)
                intent.putExtra(PegDeskExtraIntent.SHIFT_USER_ID, shiftId.toString())
                startActivity(intent)
                customDialog.dismiss()
            }
            dialogView.findViewById<TextView>(R.id.btnCancel).setOnClickListener {
                // User cancelled the dialog
                customDialog.dismiss()
            }

            customDialog.show()
        }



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
                        calendarSelectedDate.time =
                            Date.from(selectedDate.atStartOfDay(ZoneId.systemDefault()).toInstant())
                        binding.weekView.scrollToDate(calendarSelectedDate)
                        adapter.onRangeChanged(selectedDate, day.date)

                        binding.shiftCalendarView.notifyDateChanged(day.date)
                        binding.selectedDateTv.setText(selectedDate.dayOfWeek.toString() + "," + selectedDate.month + "," + selectedDate.dayOfMonth + "," + selectedDate.year)
                        oldDate?.let {
                            //shiftCalendarView.notifyDateChanged(oldDate)

                            val calendarOldDate = Calendar.getInstance()
                            calendarOldDate.time =
                                Date.from(oldDate.atStartOfDay(ZoneId.systemDefault()).toInstant())
                            binding.shiftCalendarView.notifyDateChanged(oldDate)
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

        binding.shiftCalendarView.dayBinder = object : WeekDayBinder<DayViewContainer> {
            override fun create(view: View) = DayViewContainer(view)

            @RequiresApi(Build.VERSION_CODES.M)
            override fun bind(container: DayViewContainer, data: WeekDay) = container.bind(data)
        }


        binding.shiftCalendarView.weekScrollListener = { weekDays ->
            binding.shiftTvDateMonth.text = getWeekPageTitle(weekDays)
        }

        val currentMonth = YearMonth.now()
        binding.shiftCalendarView.setup(
            currentMonth.minusMonths(1).atDay(1),
            currentMonth.plusMonths(11).atEndOfMonth(),
            firstDayOfWeekFromLocale()
        )
        binding.shiftCalendarView.scrollToDate(selectedDate)

        binding.shiftFromDateTV.setOnClickListener {
            val date = binding.shiftFromDateTV.text.toString().getDateFromMonthFirst()
            showStartDatePicker(date)

        }

        binding.shiftToDateTV.setOnClickListener {
            val date = binding.shiftToDateTV.text.toString().getDateFromMonthFirst()
            showEndDatePicker(date)

        }

    }

    private fun onRangeChanged(startDate: LocalDate, endDate: LocalDate) {
        val rangeDateText = buildDateRangeText(startDate, endDate)
        calendarCurrentDate = startDate.toString()

        PegLog.d(TAG, "StartDate " + startDate.toString())
        // currentDay =DateHelper.getCurrentDayInFullText(startDate.toString()?:"")

        getShiftDetails(
            startDate.toString() + "T" + formatedStartTime,
            DateHelper.addOneDayToDate(endDate.toString()) + "T" + formatedEndTime,
            shiftId ?: ""
        )
        PegLog.d(TAG, "RangeDate $rangeDateText")


        //  getShiftDetails(DateHelper.convertSelectedStartDate(startDate.toString()), DateHelper.convertSelectedEndDate(endDate.toString()), shiftId ?: "")
        binding.selectedDateTv.text = rangeDateText
        currentDay = DateHelper.getCurrentDayInFullText(calendarCurrentDate ?: "")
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

                    binding.shiftFromDateTV.text = selectedCalendar.time.convertDateToReadableFormat()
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

                binding.shiftToDateTV.text = selectedCalendar.time.convertDateToReadableFormat()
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


    private fun onLoadMore(startDate: LocalDate, endDate: LocalDate) {
        /*  getShiftDetails(
              startDate.toString(),
              endDate.toString(),
              shiftId ?: ""
          )*/

    }

    fun getShiftDetails(fromDate: String, toDate: String, frontLineId: String) {
        scheduleViewModel.getShiftDetails(fromDate, toDate, frontLineId)
        showProgress()

    }

    override fun initObservers() {
        scheduleViewModel.shiftDetailsLiveData.observe(
            this,
            androidx.lifecycle.Observer { shiftDetails ->
                if (shiftDetails != null) {
                    hideProgress()

                    val events = mutableListOf<MyEvent>()

                    when (shiftDetails.data.size) {
                        1 -> {
                            processShiftDetail(shiftDetails.data[0], events)
                        }

                        2 -> {
                            processShiftDetail(shiftDetails.data[0], events)
                            processShiftDetailSecond(shiftDetails.data[1], events)
                        }

                        3 -> {
                            processShiftDetail(shiftDetails.data[0], events)
                            processShiftDetailSecond(shiftDetails.data[1], events)
                            processShiftDetailThird(shiftDetails.data[2], events)
                        }

                        else -> {
                            Log.d("message", "Unexpected list size: ${shiftDetails.data.size}")
                        }
                    }

                    if (events.isNotEmpty()) {
                        adapter.submitList(events.toList())
                    } else {
                        Log.d("message", "No valid events to display")
                        adapter.submitList(mutableListOf())
                    }
                } else {
                    Log.d("message", "Shift details are null, clearing adapter")
                    adapter.submitList(mutableListOf())
                }

            })


    }

    private fun processShiftDetail(shiftDetail: ShiftDetailsData, events: MutableList<MyEvent>) {

        Log.d("Debug", "Processing first shift detail")

        val shift = shiftDetail.shift

        val slot = shiftDetail.slot

        if (slot != null && shift != null && slot.start != null && slot.end != null) {
            val userTimeZone = PegDeskApp.getLoggedInUser(this)
            val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

            val timezoneType = TimeZoneType.from(
                timeZoneCode.zoneId
            )

//            val checkPDFStartTime = DateHelper.dayLightTime(
//                shift.start_date.substringBefore('T'),
//                slot.start,
//                timeZoneCode.zoneId
//            )
//            val checkPDFEndTime = DateHelper.dayLightTime(
//                shift.end_date.substringBefore('T'),
//                slot.end,
//                timeZoneCode.zoneId
//            )

            PegLog.d(TAG, "ZoneStartTime $"+slot.start)
            PegLog.d(TAG, "ZoneEndTime $"+slot.end)

            val dayLightCalculation =DateHelper.dayLightCodeCalcualtion(timeZoneCode.zoneId?:"",shiftDetail.date?:"")

            if (dayLightCalculation) {

                Log.d("message", "Mathes"+ timezoneType.dayLightTimeCode)

                val zoneTime = DateHelper.getUserZoneStartEndTime(slot.start, slot.end, timeZoneCode.zoneId)

                zoneTime?.let {
                    Log.d("UserTime", "ZoneStartTime ${it.startTime}, ZoneEndTime ${it.endTime}")

                    ZoneStartTime = it.startTime

                    ZoneEndTime = it.endTime

                } ?: Log.e("UserTime", "Failed to convert time for zone")

                val zoneStartTime = ZoneStartTime

                val zoneEndTime = ZoneEndTime

//                val zoneStartTime = DateHelper.formatTimeWithDST(
//                    slot.start
//                )

//                val zoneEndTime = DateHelper.formatTimeWithDST(
//                    slot.end
//                )

                PegLog.d(TAG, "ZoneStartTime $zoneStartTime")
                PegLog.d(TAG, "ZoneEndTime $zoneEndTime")

                if (shiftDetail.status.equals("cancelled", ignoreCase = true)) {
                    Log.d("message", "Shift cancelled")
                } else {
                    if (shiftDetail.day.equals(currentDay, true) &&
                        DateHelper.isDateWithinRange(calendarCurrentDate ?: "", slot.start, slot.end)
                    ) {
                        val id = kotlin.random.Random.nextInt(100).toLong()
                        val myEvent = MyEvent(
                            id,
                            "",
                            slot.start,
                            slot.end,
                            ContextCompat.getColor(this, R.color.availability_color),
                            DateHelper.getDayasText(slot.start),
                            DateHelper.getCurrentDayInFullText(calendarCurrentDate ?: ""),
                            zoneStartTime,
                            zoneEndTime,
                            calendarCurrentDate
                        )
                        events.add(myEvent)
                    }
                }

            } else {

                Log.d("message", "Mathes"+  timezoneType.code)

                val zoneTime = DateHelper.getUserZoneStartEndTime(slot.start, slot.end, timeZoneCode.zoneId)

                zoneTime?.let {
                    Log.d("UserTime", "ZoneStartTime ${it.startTime}, ZoneEndTime ${it.endTime}")

                    ZoneStartTime = it.startTime

                    ZoneEndTime = it.endTime

                } ?: Log.e("UserTime", "Failed to convert time for zone")

                val zoneStartTime = ZoneStartTime

                val zoneEndTime = ZoneEndTime

//                val zoneStartTime = DateHelper.formatTimeWithDST(
//                    slot.start
//                )
//
//                val zoneEndTime = DateHelper.formatTimeWithDST(
//                    slot.end
//                )

                PegLog.d(TAG, "ZoneStartTime $zoneStartTime")
                PegLog.d(TAG, "ZoneEndTime $zoneEndTime")

                if (shiftDetail.status.equals("cancelled", ignoreCase = true)) {
                    Log.d("message", "Shift cancelled")
                } else {
                    if (shiftDetail.day.equals(currentDay, true) &&
                        DateHelper.isDateWithinRange(calendarCurrentDate ?: "", slot.start, slot.end)
                    ) {
                        val id = kotlin.random.Random.nextInt(100).toLong()
                        val myEvent = MyEvent(
                            id,
                            "",
                            slot.start,
                            slot.end,
                            ContextCompat.getColor(this, R.color.availability_color),
                            DateHelper.getDayasText(slot.start),
                            DateHelper.getCurrentDayInFullText(calendarCurrentDate ?: ""),
                            zoneStartTime,
                            zoneEndTime,
                            calendarCurrentDate
                        )
                        events.add(myEvent)
                    }
                }
            }

        }
    }

    private fun processShiftDetailSecond(shiftDetail: ShiftDetailsData, events: MutableList<MyEvent>) {
        Log.d("Debug", "Processing second shift detail")
        val shift = shiftDetail.shift

        val slot = shiftDetail.slot

        PegLog.d(TAG, "ZoneStartTime $"+slot.start)
        PegLog.d(TAG, "ZoneEndTime $"+slot.start)

        if (slot != null && shift != null && slot.start != null && slot.end != null) {
            val userTimeZone = PegDeskApp.getLoggedInUser(this)
            val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

            val timezoneType = TimeZoneType.from(
                timeZoneCode.zoneId
            )

            PegLog.d(TAG, "ZoneStartTime $"+slot.start)
            PegLog.d(TAG, "ZoneEndTime $"+slot.end)

            val dayLightCalculation =DateHelper.dayLightCodeCalcualtion(timeZoneCode.zoneId?:"",shiftDetail.date?:"")

            if (dayLightCalculation) {

                Log.d("message", "Mathes"+ timezoneType.dayLightTimeCode)

                val zoneTime = DateHelper.getUserZoneStartEndTime(slot.start, slot.end, timeZoneCode.zoneId)

                zoneTime?.let {
                    Log.d("UserTime", "ZoneStartTime ${it.startTime}, ZoneEndTime ${it.endTime}")

                    ZoneStartTime = it.startTime

                    ZoneEndTime = it.endTime

                } ?: Log.e("UserTime", "Failed to convert time for zone")

                val zoneStartTime = ZoneStartTime

                val zoneEndTime = ZoneEndTime

//                val zoneStartTime = DateHelper.formatTimeWithDST(
//                    slot.start
//                )
//
//                val zoneEndTime = DateHelper.formatTimeWithDST(
//                    slot.end
//                )

                // val zoneStartTime = DateHelper.getUserTimeZoneDateandTime(checkPDFStartTime, timeZoneCode)
                // val zoneEndTime = DateHelper.getUserTimeZoneDateandTime(checkPDFEndTime, timeZoneCode)

                PegLog.d(TAG, "ZoneStartTime $zoneStartTime")
                PegLog.d(TAG, "ZoneEndTime $zoneEndTime")

                if (shiftDetail.status.equals("cancelled", ignoreCase = true)) {
                    Log.d("message", "Shift cancelled")
                } else {
                    val id = kotlin.random.Random.nextInt(100).toLong()
                    val leaveColor = ContextCompat.getColor(this, R.color.availability_color)
                    Log.d("ColorCheck", "Leave color: $leaveColor")
                    val myEvent = MyEvent(
                        id,
                        "",
                        slot.start,
                        slot.end,
                        leaveColor,
                        DateHelper.getDayasText(slot.start),
                        DateHelper.getCurrentDayInFullText(calendarCurrentDate ?: ""),
                        zoneStartTime,
                        zoneEndTime,
                        calendarCurrentDate
                    )
                    events.add(myEvent)
                    Log.d("Debug", "Added event with leave color")
                }

            } else {

                Log.d("message", "Mathes"+  timezoneType.code)

                val zoneTime = DateHelper.getUserZoneStartEndTime(slot.start, slot.end, timeZoneCode.zoneId)

                zoneTime?.let {
                    Log.d("UserTime", "ZoneStartTime ${it.startTime}, ZoneEndTime ${it.endTime}")

                    ZoneStartTime = it.startTime

                    ZoneEndTime = it.endTime

                } ?: Log.e("UserTime", "Failed to convert time for zone")

                val zoneStartTime = ZoneStartTime

                val zoneEndTime = ZoneEndTime

//                val zoneStartTime = DateHelper.formatTimeWithDST(
//                    slot.start
//                )
//
//                val zoneEndTime = DateHelper.formatTimeWithDST(
//                    slot.end
//                )

                PegLog.d(TAG, "ZoneStartTime $zoneStartTime")
                PegLog.d(TAG, "ZoneEndTime $zoneEndTime")

                if (shiftDetail.status.equals("cancelled", ignoreCase = true)) {
                    Log.d("message", "Shift cancelled")
                } else {
                    val id = kotlin.random.Random.nextInt(100).toLong()
                    val leaveColor = ContextCompat.getColor(this, R.color.availability_color)
                    Log.d("ColorCheck", "Leave color: $leaveColor")
                    val myEvent = MyEvent(
                        id,
                        "",
                        slot.start,
                        slot.end,
                        leaveColor,
                        DateHelper.getDayasText(slot.start),
                        DateHelper.getCurrentDayInFullText(calendarCurrentDate ?: ""),
                        zoneStartTime,
                        zoneEndTime,
                        calendarCurrentDate
                    )
                    events.add(myEvent)
                    Log.d("Debug", "Added event with leave color")
                }
            }
        } else {
            Log.d("Debug", "Shift detail is null or has invalid date")
        }
    }

    private fun processShiftDetailThird(shiftDetail: ShiftDetailsData, events: MutableList<MyEvent>) {
        Log.d("Debug", "Processing third shift detail")
        val shift = shiftDetail.shift

        val slot = shiftDetail.slot

        if (slot != null && shift != null && slot.start != null && slot.start != null) {
            val userTimeZone = PegDeskApp.getLoggedInUser(this)
            val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

            val timezoneType = TimeZoneType.from(
                timeZoneCode.zoneId
            )

            PegLog.d(TAG, "ZoneStartTime $"+slot.start)
            PegLog.d(TAG, "ZoneEndTime $"+slot.end)

            val dayLightCalculation =DateHelper.dayLightCodeCalcualtion(timeZoneCode.zoneId?:"",shiftDetail.date?:"")

            if (dayLightCalculation) {

                Log.d("message", "Mathes"+ timezoneType.dayLightTimeCode)

                val zoneTime = DateHelper.getUserZoneStartEndTime(slot.start, slot.end, timeZoneCode.zoneId)

                zoneTime?.let {
                    Log.d("UserTime", "ZoneStartTime ${it.startTime}, ZoneEndTime ${it.endTime}")

                    ZoneStartTime = it.startTime

                    ZoneEndTime = it.endTime

                } ?: Log.e("UserTime", "Failed to convert time for zone")

                val zoneStartTime = ZoneStartTime

                val zoneEndTime = ZoneEndTime

                // val zoneStartTime = DateHelper.getUserTimeZoneDateandTime(checkPDFStartTime, timeZoneCode)
                // val zoneEndTime = DateHelper.getUserTimeZoneDateandTime(checkPDFEndTime, timeZoneCode)

                PegLog.d(TAG, "ZoneStartTime $zoneStartTime")
                PegLog.d(TAG, "ZoneEndTime $zoneEndTime")

                if (shiftDetail.status.equals("cancelled", ignoreCase = true)) {
                    Log.d("message", "Shift cancelled")
                } else {
                    val id = kotlin.random.Random.nextInt(100).toLong()
                    val leaveColor = ContextCompat.getColor(this, R.color.availability_color)
                    Log.d("ColorCheck", "Leave color: $leaveColor")
                    val myEvent = MyEvent(
                        id,
                        "",
                        slot.start,
                        slot.end,
                        leaveColor,
                        DateHelper.getDayasText(slot.start),
                        DateHelper.getCurrentDayInFullText(calendarCurrentDate ?: ""),
                        zoneStartTime,
                        zoneEndTime,
                        calendarCurrentDate
                    )
                    events.add(myEvent)
                    Log.d("Debug", "Added event with leave color")
                }

            } else {

                Log.d("message", "Mathes"+  timezoneType.code)

                val zoneTime = DateHelper.getUserZoneStartEndTime(slot.start, slot.end, timeZoneCode.zoneId)

                zoneTime?.let {
                    Log.d("UserTime", "ZoneStartTime ${it.startTime}, ZoneEndTime ${it.endTime}")

                    ZoneStartTime = it.startTime

                    ZoneEndTime = it.endTime

                } ?: Log.e("UserTime", "Failed to convert time for zone")

                val zoneStartTime = ZoneStartTime

                val zoneEndTime = ZoneEndTime

//                val zoneStartTime = DateHelper.formatTimeWithDST(
//                    slot.start
//                )
//
//                val zoneEndTime = DateHelper.formatTimeWithDST(
//                    slot.end
//                )

                PegLog.d(TAG, "ZoneStartTime $zoneStartTime")
                PegLog.d(TAG, "ZoneEndTime $zoneEndTime")

                if (shiftDetail.status.equals("cancelled", ignoreCase = true)) {
                    Log.d("message", "Shift cancelled")
                } else {
                    val id = kotlin.random.Random.nextInt(100).toLong()
                    val leaveColor = ContextCompat.getColor(this, R.color.availability_color)
                    Log.d("ColorCheck", "Leave color: $leaveColor")
                    val myEvent = MyEvent(
                        id,
                        "",
                        slot.start,
                        slot.end,
                        leaveColor,
                        DateHelper.getDayasText(slot.start),
                        DateHelper.getCurrentDayInFullText(calendarCurrentDate ?: ""),
                        zoneStartTime,
                        zoneEndTime,
                        calendarCurrentDate
                    )
                    events.add(myEvent)
                    Log.d("Debug", "Added event with leave color")
                }
            }

        } else {
            Log.d("Debug", "Shift detail is null or has invalid date")
        }
    }

    private fun buildDateRangeText(startDate: LocalDate, endDate: LocalDate): String {
        return DateHelper.getMonthinTextCalendarView(startDate.toString())

    }


    override fun onErrorCalled(it: ErrorModel?) {
        showSnackbar(it?.message)
        it?.let {
            hideProgress()
        }
    }

    override fun onResume() {
        getShiftDetails(
            DateHelper.getOnlyCurrentDate() + "T" + formatedStartTime,
            DateHelper.getAvailablityDateNew()+ "T" + formatedEndTime,
            shiftId ?: ""
        )
        super.onResume()
    }

}