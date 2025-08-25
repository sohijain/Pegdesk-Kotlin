package com.pegdesk.android.repository.com.pegdesk.android.model.pojo

import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.endOfDay
import com.pegdesk.android.enums.FilterType
import com.pegdesk.android.enums.SessionType
import com.pegdesk.android.enums.StatusType
import com.pegdesk.android.startOfDay
import java.util.Date

data class PayrollFrontlineSubTaskTicketFilter(
    var sessionType: SessionType = PegDeskApp.selectedSessionType,
    var statusType: StatusType = StatusType.isOpen,
    var filterType: FilterType? = null,
    var id: String? = null,

    ) {

    var fromDate: Date? = null
        set(value) {
            field = value?.startOfDay()
        }
    var toDate: Date? = null
        set(value) {
            field = value?.endOfDay()
        }

    fun parse(payrollFrontlineSubTaskTicketFilter: PayrollFrontlineSubTaskTicketFilter) {
        sessionType = payrollFrontlineSubTaskTicketFilter.sessionType
        statusType = payrollFrontlineSubTaskTicketFilter.statusType
        fromDate = payrollFrontlineSubTaskTicketFilter.fromDate
        toDate = payrollFrontlineSubTaskTicketFilter.toDate
        filterType = payrollFrontlineSubTaskTicketFilter.filterType
        id =payrollFrontlineSubTaskTicketFilter.id

    }

    fun isDifferentFrom(payrollFrontlineSubTaskTicketFilter: PayrollFrontlineSubTaskTicketFilter): Boolean {
        if (sessionType != payrollFrontlineSubTaskTicketFilter.sessionType)
            return true
        else if (sessionType != payrollFrontlineSubTaskTicketFilter.sessionType)
            return true
        else if (!(filterType?.equals(payrollFrontlineSubTaskTicketFilter.filterType) ?: true))
            return true
        else if (!(fromDate?.time?.equals(payrollFrontlineSubTaskTicketFilter.fromDate?.time)
                ?: true) || !(toDate?.time?.equals(payrollFrontlineSubTaskTicketFilter.toDate?.time)
                ?: true)
        )
            return true
        else
            return false
    }
}
