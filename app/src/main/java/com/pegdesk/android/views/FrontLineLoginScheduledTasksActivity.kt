package com.pegdesk.android.views

import android.os.Bundle
import com.prolificinteractive.materialcalendarview.MaterialCalendarView
import com.prolificinteractive.materialcalendarview.CalendarDay
import com.prolificinteractive.materialcalendarview.OnMonthChangedListener
import com.pegdesk.android.databinding.FragmentInspectionScheduleBinding
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.util.Calendar

class FrontLineLoginScheduledTasksActivity : MyAppCompatActivity() {

    private lateinit var binding: FragmentInspectionScheduleBinding

    companion object {
        private const val TAG = "FrontLineLoginScheduledTasksActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = FragmentInspectionScheduleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initViews()
    }

    override fun initObservers() {
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    private fun initViews() {
        setupCalendarView()
        loadInitialData()
    }

    private fun setupCalendarView() {
        try {
            binding.calendarView.setOnMonthChangedListener(object : OnMonthChangedListener {
                override fun onMonthChanged(widget: MaterialCalendarView?, date: CalendarDay?) {
                    date?.let { calendarDay ->
                        PegLog.d(TAG, "Month changed to: ${calendarDay.month}/${calendarDay.year}")

                        val calendar = Calendar.getInstance().apply {
                            set(Calendar.YEAR, calendarDay.year)
                            set(Calendar.MONTH, calendarDay.month - 1) // CalendarDay month is 1-based, Calendar is 0-based
                            set(Calendar.DAY_OF_MONTH, 1) // Set to first day of month
                        }

                        val firstDate = DateHelper.getFirstDayofMonth(calendar.time.toString())
                        val lastDate = DateHelper.getLastDayofMonth(calendar.time.toString())

                        PegLog.d(TAG, "Date range: $firstDate to $lastDate")

                    }
                }
            })

            // Setup day click listener
            binding.calendarView.setOnDateChangedListener { _, date, _ ->
                handleDateClick(date)
            }

        } catch (e: Exception) {
            PegLog.e(TAG, "Error setting up calendar view: ${e.message}")
        }
    }

    private fun handleDateClick(selectedDate: CalendarDay) {
        try {
            val clickedLocalDate = selectedDate.date
            PegLog.d(TAG, "Selected date: $clickedLocalDate")

            val clickedCalendar = Calendar.getInstance().apply {
                set(Calendar.YEAR, selectedDate.year)
                set(Calendar.MONTH, selectedDate.month - 1) // CalendarDay month is 1-based
                set(Calendar.DAY_OF_MONTH, selectedDate.day)
            }

            val convertToStartTime = DateHelper.getStartTime(clickedCalendar.time.toString())
            PegLog.d(TAG, "ConvertStartTime: $convertToStartTime")

            // TODO: Uncomment and implement your event handling logic here
            /*
            inspectionScheduleList.forEach { scheduleResponse ->
                run breaking@{
                    scheduleResponse.events.forEach { event ->
                        PegLog.d(TAG, "StartTime: ${event.start_time}")
                        val removeTime = DateHelper.getDateOnlyInStartTimeFormatted(event.start_time)
                        PegLog.d(TAG, "After Removing Time: $removeTime")

                        if (event.start_time.contains(convertToStartTime)) {
                            val scheduleId = event.schedule_id
                            val intent = Intent(
                                this@FrontLineLoginScheduledTasksActivity,
                                InspectionScheudleEventActivity::class.java
                            ).apply {
                                putExtra(PegDeskExtraIntent.INSPECTION_SCHEDULE_ID, scheduleId)
                                putExtra(PegDeskExtraIntent.EVENT_DATE, convertToStartTime)
                            }
                            startActivity(intent)
                            return@breaking
                        }
                    }
                }
            }
            */

        } catch (e: Exception) {
            PegLog.e(TAG, "Error handling date click: ${e.message}")
        }
    }

    private fun loadInitialData() {
        try {
            val mCalendar = Calendar.getInstance()
            val firstDate = DateHelper.getFirstDate(Calendar.MONTH, mCalendar)
            val lastDate = DateHelper.getLastDate(Calendar.MONTH, mCalendar)

            PegLog.d(TAG, "Loading initial data for range: $firstDate to $lastDate")



        } catch (e: Exception) {
            PegLog.e(TAG, "Error loading initial data: ${e.message}")
        }
    }
}