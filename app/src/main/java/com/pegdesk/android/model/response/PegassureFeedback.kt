package com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.retrofit.inner.AttachmentsAttributesItem

data class PegassureFeedback(

    @SerializedName("id"                  ) var id                : Int?                   = null,
    @SerializedName("account_id"          ) var accountId         : String?                = null,
    @SerializedName("rating"              ) var rating            : String?                = null,
    @SerializedName("feedback_created_at" ) var feedbackCreatedAt : String?                = null,
    @SerializedName("time"                ) var time              : String?                = null,
    @SerializedName("day"                 ) var day               : String?                = null,
    @SerializedName("comment"             ) var comment           : String?                = null,
    @SerializedName("area_id"             ) var areaId            : String?                = null,
    @SerializedName("frontline_task_id"   ) var frontlineTaskId   : String?                = null,
    @SerializedName("created_at"          ) var createdAt         : String?                = null,
    @SerializedName("updated_at"          ) var updatedAt         : String?                = null,
    @SerializedName("attachments"         ) var attachments       : List<AttachmentsAttributesItem>? = arrayListOf(),
    @SerializedName("deficiencies"        ) var deficiencies      : ArrayList<Deficiencies>      = arrayListOf()
)
