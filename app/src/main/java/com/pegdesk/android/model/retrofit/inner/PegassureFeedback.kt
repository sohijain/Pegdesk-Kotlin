package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.database.entities.UserEntity

data class PegassureFeedback(

    @field:SerializedName("id")
    val id: Int? = null,

    @field:SerializedName("account_id")
    val accountId: String? = null,

    @field:SerializedName("rating")
    val rating: String? = null,

    @field:SerializedName("feedback_created_at")
    val feedbackCreatedAt: String? = null,

    @field:SerializedName("time")
    val time: String? = null,

    @field:SerializedName("day")
    val day: String? = null,

    @field:SerializedName("attachments")
    val attachments: List<AttachmentsAttributesItem>? = null,

    @field:SerializedName("comment")
    val comment: String? = null,

    @field:SerializedName("area_id")
    val areaId: String? = null,

    @field:SerializedName("frontline_task_id")
    val frontlineTaskId: String? = null,

    @field:SerializedName("created_at")
    val createdAt: String? = null,

    @field:SerializedName("updated_at")
    val updatedAt: String? = null,

    @field:SerializedName("deficiencies")
    val deficiencies: List<Deficiency>? = null,

    )

