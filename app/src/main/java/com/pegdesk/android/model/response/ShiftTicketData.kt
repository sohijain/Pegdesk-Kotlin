package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class ShiftTicketData(

    @SerializedName("id")
    val id: Int?,
    @SerializedName("status")
    val status: String?= null,
    @SerializedName("user_id")
    val user_id: String?= null,
    @SerializedName("subject")
    val subject: String?= null
)