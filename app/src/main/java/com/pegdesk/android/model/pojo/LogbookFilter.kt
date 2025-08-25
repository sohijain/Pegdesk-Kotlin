package com.pegdesk.android.model.pojo

import com.example.example.Logbooks
import com.pegdesk.android.endOfDay
import com.pegdesk.android.startOfDay
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.enums.FilterType
import com.pegdesk.android.enums.SessionType
import com.pegdesk.android.enums.StatusType
import com.pegdesk.android.model.retrofit.inner.AccountsInfoItem
import com.pegdesk.android.repository.com.pegdesk.android.enums.LogbookStatusType
import java.util.*

data class LogbookFilter(
    var sessionType: SessionType = PegDeskApp.selectedSessionType,
    var statusType: LogbookStatusType = LogbookStatusType.isPending,
    var logbookName: String? = null,
    var id: String? = null,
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

    fun parse(newFilter: LogbookFilter) {
        sessionType = newFilter.sessionType
        statusType = newFilter.statusType
        id = newFilter.id
        job = newFilter.job
        fromDate = newFilter.fromDate
        toDate = newFilter.toDate
        logbookName = newFilter.logbookName
    }

    fun clearMore() {
        job = null
        fromDate = null
        toDate = null
    }

    fun isDifferentFrom(ticketFilter: LogbookFilter): Boolean {
        if (sessionType != ticketFilter.sessionType)
            return true
        else if (sessionType != ticketFilter.sessionType)
            return true
        else if (!(fromDate?.time?.equals(ticketFilter.fromDate?.time)
                ?: true) || !(toDate?.time?.equals(ticketFilter.toDate?.time)
                ?: true)
        )
            return true
        else if (!(id?.equals(ticketFilter.id) ?: true))
            return true
        else
            return false
    }

    /*fun canAdd(ticketItem: TicketItem): Boolean {
        var canAdd = true

        if(ticketItem.mode != null || !ticketItem.mode.equals(sessionType.key)){
            canAdd = false
        }
        if(!ticketItem.status.equals(statusType.key)){
            canAdd = false
        }
        id?.let {
            if(!it.equals(ticketItem.id))
                canAdd = false
        }
        job?.let {
            if(!it.equals(ticketItem.accountInfo?.id))
                canAdd = false
        }
        fromDate?.let {
            if(it.before(DateHelper.getDateFromTzString(ticketItem.createdAt,null)))
                canAdd = false
        }
        toDate?.let {
            if(it.after(DateHelper.getDateFromTzString(ticketItem.createdAt,null)))
                canAdd = false
        }

        return canAdd
    }*/
}