package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class CurrentTicketNewData(

    @SerializedName("id")
    val id: Int?,
    @SerializedName("name")
    val name: String?= null,
    @SerializedName("tickets")
    val tickets: ArrayList<TicketsData>
)

data class TicketsData(
    @SerializedName("id")
    val id: Int?,
    @SerializedName("status")
    val status: String?= null,
    @SerializedName("user_id")
    val user_id: String?= null
)