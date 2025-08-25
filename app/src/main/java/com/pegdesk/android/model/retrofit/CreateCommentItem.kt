package com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.AttachmentsAttributesItem
import com.pegdesk.android.model.retrofit.inner.Photopath
import com.pegdesk.android.model.retrofit.inner.UserItem

data class CreateCommentItem(


    @field:SerializedName("id")
    val id: String = PegDeskApp.getLocalID(),

    @field:SerializedName("user_id")
    val userId: String? = null,

    @field:SerializedName("ticket_id")
    var ticketId: String? = null,

    @field:SerializedName("description")
    var description: String? = null,

    @field:SerializedName("created_at")
    val createdAt: String? = null,

    @field:SerializedName("updated_at")
    val updatedAt: String? = null,

    @field:SerializedName("active_status")
    val activeStatus: String? = "active",

    @field:SerializedName("is_sync")
    var isSync: Boolean = true,

    @field:SerializedName("user")
    val user: UserItem? = null,

    @field:SerializedName("attachments")
    var attachmentsAttributes: List<AttachmentsAttributesItem>? = null,

    @field:SerializedName("attachment_paths")
    var attachmentPath: List<Photopath>? = null,

    ):BaseResponse()