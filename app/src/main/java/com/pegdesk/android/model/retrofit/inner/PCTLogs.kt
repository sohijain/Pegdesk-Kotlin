package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName

data class PCTLogs(
    @field:SerializedName("id")
    val id: Int? = null,

    @field:SerializedName("ticket_id")
    val ticketId: String? = null,

    @field:SerializedName("first_name")
    val first_name: String? = null,

    @field:SerializedName("last_name")
    val last_name: String? = null,

    @field:SerializedName("email")
    val email: String? = null,

    @field:SerializedName("floor")
    val floor: String? = null,

    @field:SerializedName("department")
    val department: String? = null
)
