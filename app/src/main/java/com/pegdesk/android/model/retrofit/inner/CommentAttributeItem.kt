package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.database.entities.CommentEntity
import com.pegdesk.android.database.entities.combined.CommentWithAllAttributes
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.removeNulls
import com.pegdesk.android.utils.JsonUtils
import org.json.JSONArray
import org.json.JSONObject

data class CommentAttributeItem(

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

    @field:SerializedName("attachments_attributes")
    var attachmentsAttributes: List<AttachmentsAttributesItem>? = null,

    @field:SerializedName("attachment_paths")
    var attachmentPath: List<Photopath>? = null,

    ){


    override fun equals(other: Any?): Boolean {
        other?.let {
            if (it is CommentAttributeItem && it.id != null && id != null) {
                return id.equals(it.id)
            }
        }
        return super.equals(other)
    }

    fun toEntity(): CommentEntity {
        return CommentEntity(
            id ,
            userId,
            ticketId,
            description,
            createdAt,
            updatedAt,
            activeStatus,
            isSync
        )
    }

    fun toRequestJson(): JSONObject {
        val string = JsonUtils.toJson(this)
        val jsonObject = JSONObject(string)
        jsonObject.remove("updated_at")
        jsonObject.remove("create_at")
        if (id.contains("loc_")) {
            jsonObject.remove("id")
        }
        jsonObject.put("attachments_attributes",attachmentsAttributes?.toRequestJson())
        val returnObject = jsonObject.removeNulls()
        return returnObject
    }
}

fun CommentWithAllAttributes.fromEntity(): CommentAttributeItem {
    return CommentAttributeItem(
        comment.id,
        comment.user_id,
        comment.ticket_id,
        comment.description,
        comment.created_at,
        comment.updated_at,
        comment.active_status,
        comment.is_sync,
        user?.fromEntityToUserItem(),
        attachmentAttributes?.map { it.fromEntity() }
    )
}

fun ArrayList<CommentAttributeItem>.toRequestJson(): JSONArray {
    val jsonArray = JSONArray()
    this.forEach {
        jsonArray.put(it.toRequestJson())
    }
    return jsonArray
}