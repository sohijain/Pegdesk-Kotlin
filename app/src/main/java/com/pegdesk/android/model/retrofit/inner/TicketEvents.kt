package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TicketEventsEntity

data class TicketEvents(
    @SerializedName("id"                 ) var id               : Int?    = null,
    @SerializedName("schedule_ticket_id" ) var scheduleTicketId : String? = null,
    @SerializedName("account_id"         ) var accountId        : String? = null,
    @SerializedName("start_time"         ) var startTime        : String? = null,
    @SerializedName("active_status"      ) var activeStatus     : String? = null,
    @SerializedName("created_at"         ) var createdAt        : String? = null,
    @SerializedName("updated_at"         ) var updatedAt        : String? = null
)

{
    fun toEntity():TicketEventsEntity{
        return TicketEventsEntity(id?:0,scheduleTicketId?:"",accountId?:"",startTime?:"",activeStatus?:"",createdAt?:"",updatedAt?:"")}
    }


fun TicketEventsEntity.fromEntity():TicketEvents{
    val ticketEvents =TicketEvents(id,scheduleTicketId,accountId,startTime,activestatus,createdAt,updatedAt)
    return ticketEvents
}



