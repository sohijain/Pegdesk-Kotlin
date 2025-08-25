package com.pegdesk.android.repository.com.pegdesk.android.model.pojo

import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.endOfDay
import com.pegdesk.android.enums.FilterType
import com.pegdesk.android.enums.SessionType
import com.pegdesk.android.model.retrofit.inner.AccountsInfoItem
import com.pegdesk.android.startOfDay
import java.util.Date

data class ShiftListFilter(
    var sessionType: SessionType = PegDeskApp.selectedSessionType,
    var statusType: String = "Open",
    var filterType: FilterType? = null,
    var leaveType :String?=null,
    var job: AccountsInfoItem? = null,

    ) {

    var fromDate: Date? = null
        set(value) {
            field = value?.startOfDay()
        }
    var toDate: Date? = null
        set(value) {
            field = value?.endOfDay()
        }

    fun parse(shiftListFilter: ShiftListFilter) {
        sessionType = shiftListFilter.sessionType
        statusType = shiftListFilter.statusType
        fromDate = shiftListFilter.fromDate
        toDate = shiftListFilter.toDate
        filterType = shiftListFilter.filterType
        leaveType =shiftListFilter.leaveType
        job = shiftListFilter.job


    }

    fun isDifferentFrom(shiftListFilter: ShiftListFilter): Boolean {
        if (sessionType != shiftListFilter.sessionType)
            return true
        else if (sessionType != shiftListFilter.sessionType)
            return true
        else if (!(filterType?.equals(shiftListFilter.filterType) ?: true))
            return true
        else if (!(fromDate?.time?.equals(shiftListFilter.fromDate?.time)
                ?: true) || !(toDate?.time?.equals(shiftListFilter.toDate?.time)
                ?: true)
        )
            return true
        else if (!(job?.equals(shiftListFilter.job) ?: true))
            return true
        else
            return false
    }
}
