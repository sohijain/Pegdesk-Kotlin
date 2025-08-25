package com.pegdesk.android.repository.com.pegdesk.android.model.pojo

import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.endOfDay
import com.pegdesk.android.enums.FilterType
import com.pegdesk.android.enums.SessionType
import com.pegdesk.android.enums.StatusType
import com.pegdesk.android.startOfDay
import java.util.Date

data class PayrollFrontlineTicketFilter(
    var sessionType: SessionType = PegDeskApp.selectedSessionType,
    var statusType: StatusType = StatusType.isOpen,
    var filterType: FilterType? = null
) {

    var fromDate: Date? = null
        set(value) {
            field = value?.startOfDay()
        }
    var toDate: Date? = null
        set(value) {
            field = value?.endOfDay()
        }

    fun parse(payrollFrontlineTicketFilter: PayrollFrontlineTicketFilter) {
        sessionType = payrollFrontlineTicketFilter.sessionType
        statusType = payrollFrontlineTicketFilter.statusType
        fromDate = payrollFrontlineTicketFilter.fromDate
        toDate = payrollFrontlineTicketFilter.toDate
        filterType = payrollFrontlineTicketFilter.filterType

    }

    fun isDifferentFrom(payrollFrontlineTicketFilter: PayrollFrontlineTicketFilter): Boolean {
        if (sessionType != payrollFrontlineTicketFilter.sessionType)
            return true
        else if (sessionType != payrollFrontlineTicketFilter.sessionType)
            return true
        else if (!(filterType?.equals(payrollFrontlineTicketFilter.filterType) ?: true))
            return true
        else if (!(fromDate?.time?.equals(payrollFrontlineTicketFilter.fromDate?.time)
                ?: true) || !(toDate?.time?.equals(payrollFrontlineTicketFilter.toDate?.time)
                ?: true)
        )
            return true
        else
            return false
    }
}
