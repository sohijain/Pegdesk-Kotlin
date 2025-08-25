package com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.FeedbackItem

data class FeedbackResponse(

    @field:SerializedName("timezone_config_id")
	val timezoneConfigId: Any? = null,

    @field:SerializedName("private")
	val jsonMemberPrivate: Boolean? = null,

    @field:SerializedName("end_time")
	val endTime: String? = null,

    @field:SerializedName("created_at")
	val createdAt: String? = null,

    @field:SerializedName("platform")
	val platform: String? = null,

    @field:SerializedName("mode")
	val mode: String? = null,

    @field:SerializedName("feedback")
	val feedback: FeedbackItem? = null,

    @field:SerializedName("score")
	val score: Int? = null,

    @field:SerializedName("start_time")
	val startTime: String? = null,

    @field:SerializedName("account_id")
	val accountId: String? = null,

    @field:SerializedName("active_status")
	val activeStatus: String? = null,

    @field:SerializedName("qqv_status")
	val qqvStatus: String? = null,

    @field:SerializedName("updated_at")
	val updatedAt: String? = null,

    @field:SerializedName("customer_status")
	val customerStatus: Boolean? = null,

    @field:SerializedName("feedback_status")
	val feedbackStatus: Boolean? = null,

    @field:SerializedName("id")
	val id: String? = null,

    @field:SerializedName("child_inspection_form_id")
	val childInspectionFormId: String? = null,

    @field:SerializedName("updated")
	val updated: Boolean? = null,

    @field:SerializedName("app_created_at")
	val appCreatedAt: String? = null
):BaseResponse()