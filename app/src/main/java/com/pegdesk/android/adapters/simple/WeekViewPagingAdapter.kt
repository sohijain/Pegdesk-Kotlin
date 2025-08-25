package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import com.alamkanak.weekview.WeekViewEntity
import com.alamkanak.weekview.jsr310.WeekViewPagingAdapterJsr310
import com.kizitonwose.calendar.core.yearMonth
import com.pegdesk.android.adapters.simple.TAG
import com.pegdesk.android.repository.com.pegdesk.android.model.response.MyEvent
import com.pegdesk.android.repository.com.pegdesk.android.model.response.toWeekViewEntity
import com.pegdesk.android.utils.PegLog
import java.time.LocalDate
import java.time.YearMonth

class WeekViewPagingAdapter( private val loadMoreHandler: (LocalDate, LocalDate) -> Unit, private val rangeChangeHandler: (LocalDate, LocalDate) -> Unit,

) : WeekViewPagingAdapterJsr310<MyEvent>() {

    override fun onCreateEntity(item: MyEvent): WeekViewEntity = item.toWeekViewEntity(context)

    override fun onLoadMore(startDate: LocalDate, endDate: LocalDate) {
        loadMoreHandler(startDate, endDate)
    }

    override fun onRangeChanged(firstVisibleDate: LocalDate, lastVisibleDate: LocalDate) {
        PegLog.d(TAG,"OnRangeChanged Invoked")
        rangeChangeHandler(firstVisibleDate, lastVisibleDate)
    }

    fun yearMonthsBetween(startDate: java.time.LocalDate, endDate: java.time.LocalDate): List<YearMonth> {
        val yearMonths = mutableListOf<YearMonth>()
        val maxYearMonth = endDate.yearMonth
        var currentYearMonth = startDate.yearMonth

        while (currentYearMonth <= maxYearMonth) {
            yearMonths += currentYearMonth
            currentYearMonth = currentYearMonth.plusMonths(1)
        }

        return yearMonths
    }

}

