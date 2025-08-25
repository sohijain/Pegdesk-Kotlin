package com.pegdesk.android.views.payroll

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
import com.pegdesk.android.helpers.DateHelper.getCalenderTimeInText
import com.pegdesk.android.helpers.DateHelper.logSpecificTimeForTimezone
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.AvailabilityAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.WeekViewPagingAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.MyEvent
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ScheduleTaskViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.payroll.AddAvailabilityNew
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase.FrontlineUsersActivity
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.displayText
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.*

class PayrollUpdatedCalendarViewActivity : MyAppCompatActivity() {
    private var frontLineId: String? = null

    private var startDate: Date? = null

    private var endDate: Date? = null
    private var calendarCurrentDate: String? = null
    private var currentDay: String? = null

    private var formatedStartTime: String? = null

    private var formatedEndTime: String? = null

    private var adapter = WeekViewPagingAdapter(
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

            binding.calendarToolbar.toolbarTitle.text =
                getString(R.string.availability_calendar_view)

        }


        binding.calendarToolbar.imgClose.setOnClickListener {
            val intent = Intent(this, FrontlineUsersActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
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
                val intent = Intent(this, ChangeInAvailabilityActivity::class.java)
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
                val intent = Intent(this, ChangeInAvailabilityActivity::class.java)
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

        formatedStartTime =
            logSpecificTimeForTimezone(timeZoneCode.toString(), combinedDateTimeObject)

        formatedEndTime = DateHelper.subtractOneMinute(formatedStartTime.toString())

        Log.d("message", "Time for timezone $formatedStartTime")

        Log.d("message", "Time for End timezone $formatedEndTime")


        frontLineId = intent.getStringExtra(PegDeskExtraIntent.SUPER_FRONTLINE_ID)
        getAvailabilityDetails(
            DateHelper.getOnlyCurrentDate() + "T" + formatedStartTime,
            DateHelper.getAvailablityDateNew() + "T" + formatedEndTime,
            frontLineId ?: ""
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
                        calendarSelectedDate.time =
                            Date.from(selectedDate.atStartOfDay(ZoneId.systemDefault()).toInstant())

                        binding.weekView.scrollToDate(calendarSelectedDate)

                        adapter.onRangeChanged(selectedDate, day.date)


                        binding.calendarView.notifyDateChanged(day.date)

                        adapter.onRangeChanged(selectedDate, day.date)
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

                        binding.selectedDateTv.setText("" + selectedDate.month + " " + selectedDate.dayOfMonth + "," + selectedDate.year)
                        // selectedDateTv.setText(selectedDate.dayOfWeek.toString() + "," + selectedDate.month + " " + selectedDate.dayOfMonth + "," + selectedDate.year)
                        oldDate?.let {
                            // calendarView.notifyDateChanged(oldDate)
                            val calendarOldDate = Calendar.getInstance()
                            calendarOldDate.time =
                                Date.from(oldDate.atStartOfDay(ZoneId.systemDefault()).toInstant())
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

        getAvailabilityDetails(
            startDate.toString() + "T" + formatedStartTime,
            DateHelper.addOneDayToDate(endDate.toString()) + "T" + formatedEndTime,
            frontLineId ?: ""
        )
        PegLog.d(TAG, "RangeDate $rangeDateText")
        binding.selectedDateTv.text = buildDateRangeText(startDate, endDate)
        currentDay = DateHelper.getCurrentDayInFullText(calendarCurrentDate ?: "")
        PegLog.d(TAG, "GetText " + currentDay)

    }


    fun getAvailabilityDetails(fromDate: String, toDate: String, frontLineId: String) {

        adapter.submitList(emptyList())
        binding.weekView.adapter = adapter
        scheduleViewModel.getAvailabilityDetails(fromDate, toDate, frontLineId)
        showProgress()

    }

    override fun initObservers() {
        scheduleViewModel.getAvailabilityDetailsLiveData.observe(this, androidx.lifecycle.Observer {
            if (it?.success == true) {
                hideProgress()

                PegLog.d(TAG, "Availability Details $it")
                if (it.data.availability != null) {
                    var availabilityStartDate: String? = null
                    var availabilityEndDate: String? = null
                    var availabilityId: Long? = null
                    var availabilityDay: String? = null
                    var availabilityStartTime: String? = null
                    var availabilityEndTime: String? = null
                    hideProgress()
                    for (i in it?.data?.availability?.indices ?: emptyList()) {
                        if (it?.data?.availability?.get(i)?.start_time != null &&
                            it?.data?.availability?.get(i)?.end_time != null &&
                            it?.data?.availability?.get(i)?.available == true) {


                            var userTimeZone = PegDeskApp.getLoggedInUser(this)
                            PegLog.d(TAG, "TimeZone " + userTimeZone?.timezone)
                            val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")
                            PegLog.d(TAG, "TimeZoneCode $timeZoneCode")

                            val timezoneType = TimeZoneType.from(
                                timeZoneCode.zoneId
                            )

                            val startTime = getCalenderTimeInText(
                                it.data.availability.get(i).start_time.toString(),
                                timeZoneCode
                            )
                            val endTime = getCalenderTimeInText(
                                it.data.availability.get(i).end_time,
                                timeZoneCode
                            )

                            PegLog.d(TAG, "NewZoneStartTime ${startTime.toUpperCase()}")
                            PegLog.d(TAG, "NewZoneEndTime ${endTime.toUpperCase()}")

                            val checkPDFStartTime = DateHelper.dayLightTime(
                                it.data.availability.get(i).start_date.substringBefore('T'),
                                it.data.availability.get(i).start_time,
                                timeZoneCode.zoneId
                            )
                            val checkPDFEndTime = DateHelper.dayLightTime(
                                it.data.availability.get(i).end_date.substringBefore('T'),
                                it.data.availability.get(i).end_time,
                                timeZoneCode.zoneId
                            )

                            val originalDate = it.data.availability.get(i).date
                            val convertedDate = DateHelper.AvailconvertDateFormat(originalDate)

                            val dayLightCalculation = DateHelper.dayLightCodeCalcualtion(
                                timeZoneCode.zoneId ?: "",
                                convertedDate ?: ""
                            )

                            if (dayLightCalculation) {

                                Log.d("message", "Mathes" + timezoneType.dayLightTimeCode)

                                val zoneStartTime = DateHelper.AvailabltyDST(
                                    DateHelper.getUserTimeZoneDateandTime(
                                        checkPDFStartTime,
                                        timeZoneCode
                                    )
                                )

                                val zoneEndTime = DateHelper.AvailabltyDST(
                                    DateHelper.getUserTimeZoneDateandTime(
                                        checkPDFEndTime,
                                        timeZoneCode
                                    )
                                )

                                if (it.data.availability.get(i).day.equals(
                                        currentDay,
                                        true
                                    ) && (DateHelper.isDateWithinRangeNew(
                                        calendarCurrentDate ?: "",
                                        it.data.availability.get(i).start_date,
                                        it.data.availability.get(i).end_date
                                    ))
                                ) {
                                    PegLog.d(
                                        TAG, "Is Available day ${currentDay} It is in Range ${
                                            DateHelper.isDateWithinRange(
                                                calendarCurrentDate ?: "",
                                                it.data.availability.get(i).start_date,
                                                it.data.availability.get(i).end_date
                                            )
                                        }"
                                    )
                                    availabilityStartDate = it.data.availability.get(i).start_date
                                    availabilityEndDate = it.data.availability.get(i).end_date
                                    availabilityDay = it.data.availability.get(i).day
                                    availabilityStartTime = zoneStartTime
                                    availabilityEndTime = zoneEndTime
                                    availabilityId = DateHelper.generateRandomLongId()
                                    PegLog.d(TAG, "Availability Id is  ${availabilityId}")

                                    val myEvent = MyEvent(
                                        availabilityId,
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
                                } else {

                                    PegLog.d(
                                        TAG, "Is Available day ${currentDay} It is in Range ${
                                            DateHelper.isDateWithinRange(
                                                calendarCurrentDate ?: "",
                                                it.data.availability.get(i).start_date,
                                                it.data.availability.get(i).end_date
                                            )
                                        }"
                                    )
                                    availabilityStartDate = it.data.availability.get(i).start_date
                                    availabilityEndDate = it.data.availability.get(i).end_date
                                    availabilityDay = it.data.availability.get(i).day
                                    availabilityStartTime = zoneStartTime
                                    availabilityEndTime = zoneEndTime
                                    availabilityId = DateHelper.generateRandomLongId()
                                    PegLog.d(TAG, "Availability Id is  ${availabilityId}")

                                    val myEvent = MyEvent(
                                        availabilityId,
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

                            } else {

                                Log.d("message", "Mathes" + timezoneType.code)

                                val zoneStartTime = DateHelper.getUserTimeZoneDateandTime(
                                    checkPDFStartTime,
                                    timeZoneCode
                                )

                                val zoneEndTime =
                                    DateHelper.getUserTimeZoneDateandTime(
                                        checkPDFEndTime,
                                        timeZoneCode
                                    )

                                if (it.data.availability.get(i).day.equals(
                                        currentDay,
                                        true
                                    ) && (DateHelper.isDateWithinRangeNew(
                                        calendarCurrentDate ?: "",
                                        it.data.availability.get(i).start_date,
                                        it.data.availability.get(i).end_date
                                    ))
                                ) {
                                    PegLog.d(
                                        TAG, "Is Available day ${currentDay} It is in Range ${
                                            DateHelper.isDateWithinRange(
                                                calendarCurrentDate ?: "",
                                                it.data.availability.get(i).start_date,
                                                it.data.availability.get(i).end_date
                                            )
                                        }"
                                    )
                                    availabilityStartDate = it.data.availability.get(i).start_date
                                    availabilityEndDate = it.data.availability.get(i).end_date
                                    availabilityDay = it.data.availability.get(i).day
                                    availabilityStartTime = zoneStartTime
                                    availabilityEndTime = zoneEndTime
                                    availabilityId = DateHelper.generateRandomLongId()
                                    PegLog.d(TAG, "Availability Id is  ${availabilityId}")

                                    val myEvent = MyEvent(
                                        availabilityId,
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
                                } else {

                                    PegLog.d(
                                        TAG, "Is Available day ${currentDay} It is in Range ${
                                            DateHelper.isDateWithinRange(
                                                calendarCurrentDate ?: "",
                                                it.data.availability.get(i).start_date,
                                                it.data.availability.get(i).end_date
                                            )
                                        }"
                                    )
                                    availabilityStartDate = it.data.availability.get(i).start_date
                                    availabilityEndDate = it.data.availability.get(i).end_date
                                    availabilityDay = it.data.availability.get(i).day
                                    availabilityStartTime = zoneStartTime
                                    availabilityEndTime = zoneEndTime
                                    availabilityId = DateHelper.generateRandomLongId()
                                    PegLog.d(TAG, "Availability Id is  ${availabilityId}")

                                    val myEvent = MyEvent(
                                        availabilityId,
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

                            /*   val zoneStartTime = DateHelper.getUserTimeZoneDateandTime(
                                   checkPDFStartTime,
                                   timeZoneCode
                               )
                               val zoneEndTime =
                                   DateHelper.getUserTimeZoneDateandTime(checkPDFEndTime, timeZoneCode)
                               PegLog.d(TAG, "ZoneStartTime $zoneStartTime")
                               PegLog.d(TAG, "ZoneEndTime $zoneEndTime")

                               val id = it.data.availability.get(i).id.toLong()
                               PegLog.d(
                                   TAG,
                                   "Day AvailabilityCheck... "+currentDay+"..." + it?.data.availability.get(i).day.equals(
                                       currentDay,true
                                   )
                               )
                               PegLog.d(
                                   TAG, "Range Check " + DateHelper.isDateWithinRange(
                                       calendarCurrentDate ?: "",
                                       it.data.availability.get(i).start_date,
                                       it.data.availability.get(i).end_date
                                   )
                               )

                               if (it.data.availability.get(i).day.equals(currentDay, true) && (DateHelper.isDateWithinRangeNew(
                                       calendarCurrentDate ?: "",
                                       it.data.availability.get(i).start_date,
                                       it.data.availability.get(i).end_date
                                   ))
                               ) {
                                   availabilityStartDate = it.data.availability.get(i).start_date
                                   availabilityEndDate = it.data.availability.get(i).end_date
                                   availabilityDay = it.data.availability.get(i).day
                                   availabilityStartTime = startTime.toUpperCase()
                                   availabilityEndTime = endTime.toUpperCase()
                                   availabilityId = kotlin.random.Random.nextInt(100).toLong()

                                   val myEvent = MyEvent(
                                       availabilityId,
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
                               } else {

                                   PegLog.d(TAG,"Is Available day ${currentDay} It is in Range ${DateHelper.isDateWithinRange(
                                       calendarCurrentDate ?: "",
                                       it.data.availability.get(i).start_date,
                                       it.data.availability.get(i).end_date
                                   )}")
                                   availabilityStartDate = it.data.availability.get(i).start_date
                                   availabilityEndDate = it.data.availability.get(i).end_date
                                   availabilityDay = it.data.availability.get(i).day
                                   availabilityStartTime = zoneStartTime
                                   availabilityEndTime = zoneEndTime
                                   availabilityId = DateHelper.generateRandomLongId()
                                   PegLog.d(TAG,"Availability Id is  ${availabilityId}")

                                   val myEvent = MyEvent(
                                       availabilityId,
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
                               } */

                        }
                    }
                }



                if (it?.data?.overwriteAvailability != null) {
                    for (i in it.data.overwriteAvailability.indices) {
                        if (it.data.overwriteAvailability.get(i).start_time != null && it.data.overwriteAvailability.get(
                                i
                            ).end_time != null
                        ) {
                            var userTimeZone = PegDeskApp.getLoggedInUser(this)
                            PegLog.d(TAG, "TimeZone " + userTimeZone?.timezone)
                            val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

                            val checkPDFStartTime = DateHelper.dayLightTime(
                                it.data.overwriteAvailability.get(i).start_date.substringBefore('T'),
                                it.data.overwriteAvailability.get(i).start_time,
                                timeZoneCode.zoneId
                            )
                            val checkPDFEndTime = DateHelper.dayLightTime(
                                it.data.overwriteAvailability.get(i).end_date.substringBefore('T'),
                                it.data.overwriteAvailability.get(i).end_time,
                                timeZoneCode.zoneId
                            )
                            val zoneStartTime = DateHelper.getUserTimeZoneDateandTime(
                                checkPDFStartTime,
                                timeZoneCode
                            )
                            val zoneEndTime =
                                DateHelper.getUserTimeZoneDateandTime(checkPDFEndTime, timeZoneCode)
                            if (DateHelper.isDateWithinRange(
                                    calendarCurrentDate ?: "",
                                    it.data.availability.get(i).start_date,
                                    it.data.availability.get(i).end_date
                                )
                            ) {
                                val id = it.data.overwriteAvailability.get(i).id.toLong()
                                val myEvent = MyEvent(
                                    id,
                                    "",
                                    it.data.overwriteAvailability.get(i).start_date,
                                    it.data.overwriteAvailability.get(i).end_date,
                                    ContextCompat.getColor(this, R.color.override_availability),
                                    DateHelper.getDayasText(
                                        it.data.overwriteAvailability.get(
                                            i
                                        ).start_date
                                    ),
                                    DateHelper.getCurrentDayInFullText(
                                        calendarCurrentDate ?: ""
                                    ),
                                    zoneStartTime,
                                    zoneEndTime,
                                    calendarCurrentDate
                                )
                                adapter.submitList(listOf(myEvent))
                            }

                        }


                    }
                }

                if (it?.data?.leaves != null) {
                    for (i in it.data.leaves.indices) {
                        if (!it.data.leaves.get(i).day_coverage.equals("full")) {
                            if (it.data.leaves.get(i).start_time != null && it.data.leaves.get(
                                    i
                                ).end_time != null
                            ) {
                                var userTimeZone = PegDeskApp.getLoggedInUser(this)
                                val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")
                                val checkPDFStartTime = DateHelper.dayLightTime(
                                    it.data.leaves.get(i).start_date.substringBefore('T'),
                                    it.data.leaves.get(i).start_time,
                                    timeZoneCode.zoneId
                                )
                                val checkPDFEndTime = DateHelper.dayLightTime(
                                    it.data.leaves.get(i).end_date.substringBefore('T'),
                                    it.data.leaves.get(i).end_time,
                                    timeZoneCode.zoneId
                                )
                                val zoneStartTime = DateHelper.getUserTimeZoneDateandTime(
                                    checkPDFStartTime,
                                    timeZoneCode
                                )
                                val zoneEndTime =
                                    DateHelper.getUserTimeZoneDateandTime(
                                        checkPDFEndTime,
                                        timeZoneCode
                                    )
                                PegLog.d(
                                    TAG, "Leave Date witnin Range " + DateHelper.isDateWithinRange(
                                        calendarCurrentDate ?: "",
                                        it.data.leaves.get(i).start_date,
                                        it.data.leaves.get(i).end_date
                                    )
                                )
                                if (DateHelper.isDateWithinRange(
                                        calendarCurrentDate ?: "",
                                        it.data.leaves.get(i).start_date,
                                        it.data.leaves.get(i).end_date
                                    )
                                ) {

                                    val id = it.data.leaves.get(i).id.toLong()
                                    val myEvent = MyEvent(
                                        id,
                                        "",
                                        it.data.leaves.get(i).start_date,
                                        it.data.leaves.get(i).end_date,
                                        ContextCompat.getColor(this, R.color.leave),
                                        DateHelper.getDayasText(it.data.leaves.get(i).start_date),
                                        DateHelper.getCurrentDayInFullText(
                                            calendarCurrentDate ?: ""
                                        ),
                                        zoneStartTime,
                                        zoneEndTime,
                                        calendarCurrentDate

                                    )
                                    adapter.submitList(listOf(myEvent))
                                }

                            }
                        } else {

                            if (it.data.leaves.get(i).day_coverage.equals("full") && it.data.leaves.get(
                                    i
                                ).status.equals("approved")
                            ) {
                                var userTimeZone = PegDeskApp.getLoggedInUser(this)

                                if (DateHelper.isDateWithinRangeNew(
                                        calendarCurrentDate ?: "",
                                        it.data.leaves.get(i).start_date,
                                        it.data.leaves.get(i).end_date
                                    )
                                ) {

                                    val id = kotlin.random.Random.nextInt(100).toLong()
                                    val myEvent = MyEvent(
                                        id,
                                        "",
                                        it.data.leaves.get(i).start_date,
                                        it.data.leaves.get(i).end_date,
                                        ContextCompat.getColor(this, R.color.leave),
                                        DateHelper.getCurrentDayInFullText(
                                            calendarCurrentDate ?: ""
                                        ),
                                        DateHelper.getCurrentDayInFullText(
                                            calendarCurrentDate ?: ""
                                        ),
                                        DateHelper.getZoneStartTime(),
                                        DateHelper.getZoneEndTime(),
                                        calendarCurrentDate

                                    )
                                    adapter.submitList(listOf(myEvent))
                                }


                            } else if (it.data.leaves.get(i).day_coverage.equals("partial") && it.data.leaves.get(
                                    i
                                ).status.equals("approved")
                            ) {
                                var userTimeZone = PegDeskApp.getLoggedInUser(this)

                                if (DateHelper.isDateWithinRange(
                                        calendarCurrentDate ?: "",
                                        it.data.leaves.get(i).start_date,
                                        it.data.leaves.get(i).end_date
                                    )
                                ) {

                                    val id = kotlin.random.Random.nextInt(100).toLong()
                                    val myEvent = MyEvent(
                                        id,
                                        "",
                                        it.data.leaves.get(i).start_date,
                                        it.data.leaves.get(i).end_date,
                                        ContextCompat.getColor(this, R.color.leave),
                                        DateHelper.getCurrentDayInFullText(
                                            calendarCurrentDate ?: ""
                                        ),
                                        DateHelper.getCurrentDayInFullText(
                                            calendarCurrentDate ?: ""
                                        ),
                                        DateHelper.getZoneStartTime(),
                                        DateHelper.getZoneEndTime(),
                                        calendarCurrentDate

                                    )
                                    adapter.submitList(listOf(myEvent))
                                }


                            }
                        }
                    }
                }
            }
        })
    }

    override fun onErrorCalled(it: ErrorModel?) {
        // showSnackbar(it?.message)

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
