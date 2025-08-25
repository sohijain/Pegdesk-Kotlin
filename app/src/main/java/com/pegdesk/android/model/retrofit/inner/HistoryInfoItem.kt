package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName

data class HistoryInfoItem(
    @field:SerializedName("id")
    val id: Int? = null,

    @field:SerializedName("ticket_id")
    val ticketId: String? = null,

    @field:SerializedName("count")
    val count: String? = null,

    @field:SerializedName("last_send_at")
    val lastSendAt: String? = null,

    @field:SerializedName("active_status")
    val activeStatus: String? = null,

    @field:SerializedName("created_at")
    val createdAt: String? = null,

    @field:SerializedName("updated_at")
    val updatedAt: String? = null,

    @field:SerializedName("accepted_at")
    val acceptedAt: String? = null,

    @field:SerializedName("resolved_at")
    val resolvedAt: String? = null,
    @field:SerializedName("email_count")
    val emailCcount: String? = null,
)
