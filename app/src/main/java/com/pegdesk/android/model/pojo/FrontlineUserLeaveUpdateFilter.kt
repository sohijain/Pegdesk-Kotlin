package com.pegdesk.android.repository.com.pegdesk.android.model.pojo

import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.endOfDay
import com.pegdesk.android.enums.FilterType
import com.pegdesk.android.enums.SessionType
import com.pegdesk.android.enums.StatusType
import com.pegdesk.android.startOfDay
import java.util.Date

data class FrontlineUserLeaveUpdateFilter(
    var sessionType: SessionType = PegDeskApp.selectedSessionType,
    var statusType: String = "Open",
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

    fun parse(frontlineUserLeaveUpdateFilter: FrontlineUserLeaveUpdateFilter) {
        sessionType = frontlineUserLeaveUpdateFilter.sessionType
        statusType = frontlineUserLeaveUpdateFilter.statusType
        fromDate = frontlineUserLeaveUpdateFilter.fromDate
        toDate = frontlineUserLeaveUpdateFilter.toDate
        filterType = frontlineUserLeaveUpdateFilter.filterType
        leaveType =frontlineUserLeaveUpdateFilter.leaveType

    }

    fun isDifferentFrom(frontlineUserLeaveUpdateFilter: FrontlineUserLeaveUpdateFilter): Boolean {
        if (sessionType != frontlineUserLeaveUpdateFilter.sessionType)
            return true
        else if (sessionType != frontlineUserLeaveUpdateFilter.sessionType)
            return true
        else if (!(filterType?.equals(frontlineUserLeaveUpdateFilter.filterType) ?: true))
            return true
        else if (!(fromDate?.time?.equals(frontlineUserLeaveUpdateFilter.fromDate?.time)
                ?: true) || !(toDate?.time?.equals(frontlineUserLeaveUpdateFilter.toDate?.time)
                ?: true)
        )
            return true
        else
            return false
    }
}
