package com.pegdesk.android.repository.com.pegdesk.android.model.pojo

import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.endOfDay
import com.pegdesk.android.enums.FilterType
import com.pegdesk.android.enums.SessionType
import com.pegdesk.android.repository.com.pegdesk.android.model.response.UserData
import com.pegdesk.android.startOfDay
import java.util.Date

data class AvailablityListsFilter(
    var sessionType: SessionType = PegDeskApp.selectedSessionType,
    var statusType: String = "Open",
    var filterType: FilterType? = null,
    var leaveType :String?=null,
    var frontline: UserData? =null,
) {

    var fromDate: Date? = null
        set(value) {
            field = value?.startOfDay()
        }
    var toDate: Date? = null
        set(value) {
            field = value?.endOfDay()
        }

    fun parse(availablityListsFilter: AvailablityListsFilter) {
        sessionType = availablityListsFilter.sessionType
        statusType = availablityListsFilter.statusType
        fromDate = availablityListsFilter.fromDate
        toDate = availablityListsFilter.toDate
        filterType = availablityListsFilter.filterType
        leaveType =availablityListsFilter.leaveType
        frontline =availablityListsFilter.frontline

    }

    fun isDifferentFrom(availablityListsFilter: AvailablityListsFilter): Boolean {
        if (sessionType != availablityListsFilter.sessionType)
            return true
        else if (sessionType != availablityListsFilter.sessionType)
            return true
        else if (!(filterType?.equals(availablityListsFilter.filterType) ?: true))
            return true
        else if (!(fromDate?.time?.equals(availablityListsFilter.fromDate?.time)
                ?: true) || !(toDate?.time?.equals(availablityListsFilter.toDate?.time)
                ?: true)
        )
            return true
        else if (!(frontline?.equals(availablityListsFilter.frontline) ?: true))
            return true
        else
            return false
    }
}
