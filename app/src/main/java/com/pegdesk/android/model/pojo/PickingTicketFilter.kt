package com.pegdesk.android.repository.com.pegdesk.android.model.pojo

import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.enums.SessionType
import com.pegdesk.android.enums.StatusType
import com.pegdesk.android.model.response.Approver
import com.pegdesk.android.model.response.Manager
import com.pegdesk.android.repository.com.pegdesk.android.enums.IsEmergencyType

data class PickingTicketFilter(
    var sessionType: SessionType = PegDeskApp.selectedSessionType,
    var statusType: StatusType = StatusType.isOpen,
    var isEmergencyType:IsEmergencyType = IsEmergencyType.none,
    var fullfilmentManager: Manager? = null,
    var approver: Approver? = null,
    var id:String?=null
) {
    fun parse(pickingTicketFilter: PickingTicketFilter) {
        sessionType = pickingTicketFilter.sessionType
        statusType = pickingTicketFilter.statusType
        isEmergencyType =pickingTicketFilter.isEmergencyType
        fullfilmentManager = pickingTicketFilter.fullfilmentManager
        approver = pickingTicketFilter.approver
        id =pickingTicketFilter.id

    }

    fun clearMore() {
        fullfilmentManager = null
        approver = null
    }

    fun isDifferentFrom(pickingTicketFilter: PickingTicketFilter): Boolean {
        if (sessionType != pickingTicketFilter.sessionType)
            return true
        else if (sessionType != pickingTicketFilter.sessionType)
            return true
        else if (approver != pickingTicketFilter.approver)
            return true
        else if (fullfilmentManager != pickingTicketFilter.fullfilmentManager)
            return true
        else if (isEmergencyType !=pickingTicketFilter.isEmergencyType){
            return true
        }
        else if (id !=pickingTicketFilter.id)
            return true
        else
            return false
    }
}
