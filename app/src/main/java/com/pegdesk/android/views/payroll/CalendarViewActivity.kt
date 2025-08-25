package com.pegdesk.android.views.payroll

import android.os.Bundle
import com.pegdesk.android.R
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.util.*

class CalendarViewActivity : MyAppCompatActivity() {

    private val calendar = Calendar.getInstance()
    private var currentMonth = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendar_view)
        // set current date to calendar and current month to currentMonth variable
        calendar.time = Date()
        currentMonth = calendar[Calendar.MONTH]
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

//        horizontalcalendarview.setContext(this@CalendarViewActivity)
//        horizontalcalendarview.setBackgroundColor(ContextCompat.getColor(this,R.color.white))
//        horizontalcalendarview.showControls(false)
//        horizontalcalendarview.setControlTint(R.color.white)
//        horizontalcalendarview.changeAccent(R.color.black)



    }

//    override fun updateMonthOnScroll(selectedDate: DayDateMonthYearModel?) {
//        selectedDateTv.text = selectedDate?.day+", "+ selectedDate?.month + " , "+selectedDate?.date+ " , "+selectedDate?.year
//
//
//    }
//
//    override fun newDateSelected(selectedDate: DayDateMonthYearModel?) {
//        selectedDateTv.text = selectedDate?.day+", "+ selectedDate?.month + " , "+selectedDate?.date+ " , "+selectedDate?.year
//
//    }


}

