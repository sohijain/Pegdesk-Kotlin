package com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class Tickets(
    @SerializedName("all_ticket_activity") var allTicketActivity: Boolean? = null,
    @SerializedName("escalation_hours") var escalationHours: String? = null,
    @SerializedName("escalation") var escalation: Boolean? = null
)
