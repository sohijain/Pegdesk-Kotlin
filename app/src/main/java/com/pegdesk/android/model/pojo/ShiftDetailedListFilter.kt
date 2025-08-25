package com.pegdesk.android.repository.com.pegdesk.android.model.pojo

import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.endOfDay
import com.pegdesk.android.enums.FilterType
import com.pegdesk.android.enums.SessionType
import com.pegdesk.android.enums.StatusType
import com.pegdesk.android.repository.com.pegdesk.android.enums.ShiftType
import com.pegdesk.android.startOfDay
import java.util.Date

data class ShiftDetailedListFilter(
    var sessionType: SessionType = PegDeskApp.selectedSessionType,
    var statusType: ShiftType = ShiftType.none,
    var filterType: FilterType? = null,
    var leaveType :String?=null
) {

    var fromDate: Date? = null
        set(value) {
            field = value?.startOfDay()
        }
    var toDate: Date? = null
        set(value) {
            field = value?.endOfDay()
        }

    fun parse(shiftDetailedListFilter: ShiftDetailedListFilter) {
        sessionType = shiftDetailedListFilter.sessionType
        statusType = shiftDetailedListFilter.statusType
        fromDate = shiftDetailedListFilter.fromDate
        toDate = shiftDetailedListFilter.toDate
        filterType = shiftDetailedListFilter.filterType
        leaveType =shiftDetailedListFilter.leaveType

    }

    fun isDifferentFrom(shiftDetailedListFilter: ShiftDetailedListFilter): Boolean {
        if (sessionType != shiftDetailedListFilter.sessionType)
            return true
        else if (sessionType != shiftDetailedListFilter.sessionType)
            return true
        else if (statusType != shiftDetailedListFilter.statusType)
            return true
        else if (!(filterType?.equals(shiftDetailedListFilter.filterType) ?: true))
            return true
        else if (!(fromDate?.time?.equals(shiftDetailedListFilter.fromDate?.time)
                ?: true) || !(toDate?.time?.equals(shiftDetailedListFilter.toDate?.time)
                ?: true)
        )
            return true
        else
            return false
    }
}
