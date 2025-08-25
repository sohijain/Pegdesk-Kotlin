package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.database.entities.FeedbackEntity
import com.pegdesk.android.database.entities.combined.FeedbackWithAnswer
import com.pegdesk.android.removeNulls
import com.pegdesk.android.utils.JsonUtils
import org.json.JSONObject

data class FeedbackItem(

    @field:SerializedName("id")
    val id: String = PegDeskApp.getLocalID(),

    @field:SerializedName("inspection_id")
    var inspectionId: String? = null,

    @field:SerializedName("status")
    val status: String? = null,

    @field:SerializedName("created_at")
    val createdAt: String? = null,

    @field:SerializedName("updated_at")
    val updatedAt: String? = null,

    @field:SerializedName("active_status")
    val activeStatus: String? = null,

    @field:SerializedName("is_sync")
    var isSync :Boolean = true,

    @field:SerializedName("answer")
    var answer: List<AnswerItem>? = null,

){
    fun toRequestJson(): JSONObject {
        val jsonObject = JSONObject()
        jsonObject.put("inspection_id",inspectionId)
        jsonObject.put("feedback_status",true)
        jsonObject.put("feedback_attributes",answer?.toRequestJSON())
        return jsonObject
    }

    fun toEntity():FeedbackEntity{
        return FeedbackEntity(id,inspectionId!!,status,createdAt,updatedAt,activeStatus, isSync)
    }
}

fun FeedbackWithAnswer.fromEntity():FeedbackItem{
    return FeedbackItem(feedback.id,feedback.inspection_id,feedback.status,feedback.created_at,feedback.updated_at,feedback.active_status,feedback.is_sync,answer?.map { it.fromEntity() })
}