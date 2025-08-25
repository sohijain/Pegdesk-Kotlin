package com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.retrofit.inner.AttachmentsAttributesItem
import com.pegdesk.android.model.retrofit.inner.Photopath

data class CommentsAttributes(
    @SerializedName("id") var id: String? = null,
    @SerializedName("description") var description: String? = null,
    @SerializedName("ticket_id") var ticketId: String? = null,
    @SerializedName("active_status") var activeStatus: Int? = null,
    @SerializedName("created_at") var createdAt: String? = null,
    @SerializedName("updated_at") var updatedAt: String? = null,
    @SerializedName("user_id") var userId: String? = null,
    @SerializedName("user") var user: ArrayList<User>? = arrayListOf(),
    @SerializedName("attachments_attributes") var attachmentsAttributes: List<AttachmentsAttributesItem>? = null,
    @field:SerializedName("attachment_paths")
    var attachmentPath: List<Photopath>? = null,
)
