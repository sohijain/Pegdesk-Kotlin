package com.pegdesk.android.repository.com.pegdesk.android.model.pojo

import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.endOfDay
import com.pegdesk.android.enums.FilterType
import com.pegdesk.android.enums.SessionType
import com.pegdesk.android.enums.StatusType
import com.pegdesk.android.startOfDay
import java.util.Date

data class GetFrontlineUserListsFilter(
    var sessionType: SessionType = PegDeskApp.selectedSessionType,
    var statusType: StatusType = StatusType.isOpen,
    var filterType: FilterType? = null,
    var leaveType :String?=null,
    var id: String? = null,
    var name: String? = null,
) {

    var fromDate: Date? = null
        set(value) {
            field = value?.startOfDay()
        }
    var toDate: Date? = null
        set(value) {
            field = value?.endOfDay()
        }

    fun parse(getFrontlineUserListsFilter: GetFrontlineUserListsFilter) {
        sessionType = getFrontlineUserListsFilter.sessionType
        statusType = getFrontlineUserListsFilter.statusType
        fromDate = getFrontlineUserListsFilter.fromDate
        toDate = getFrontlineUserListsFilter.toDate
        filterType = getFrontlineUserListsFilter.filterType
        leaveType =getFrontlineUserListsFilter.leaveType
        id =getFrontlineUserListsFilter.id

    }

    fun isDifferentFrom(getFrontlineUserListsFilter: GetFrontlineUserListsFilter): Boolean {
        if (sessionType != getFrontlineUserListsFilter.sessionType)
            return true
        else if (sessionType != getFrontlineUserListsFilter.sessionType)
            return true
        else if (!(filterType?.equals(getFrontlineUserListsFilter.filterType) ?: true))
            return true
        else if (!(fromDate?.time?.equals(getFrontlineUserListsFilter.fromDate?.time)
                ?: true) || !(toDate?.time?.equals(getFrontlineUserListsFilter.toDate?.time)
                ?: true)
        )
            return true
        else
            return false
    }
}
