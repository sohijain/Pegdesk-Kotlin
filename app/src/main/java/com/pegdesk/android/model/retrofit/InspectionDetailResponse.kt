package com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.*
import com.pegdesk.android.utils.JsonUtils

data class InspectionDetailResponse(

    @field:SerializedName("timezone_config_id")
    val timezoneConfigId: String? = null,

    @field:SerializedName("private")
    val jsonMemberPrivate: Boolean? = null,

    @field:SerializedName("address")
    val address: InspectionAddresses? = null,

    @field:SerializedName("end_time")
    val endTime: String? = null,

    @field:SerializedName("account_info")
    val accountInfo: AccountsInfoItem? = null,

    @field:SerializedName("created_at")
    val createdAt: String? = null,

    @field:SerializedName("platform")
    val platform: String? = null,

    @field:SerializedName("quotes")
    val quotes: List<QuoteItem>? = null,

    @field:SerializedName("mode")
    val mode: String? = null,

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

    @field:SerializedName("inspected_by")
    val inspectedBy: InspectedBy? = null,

    @field:SerializedName("updated")
    val updated: Boolean? = null,

    @field:SerializedName("inspection_form")
    val inspectionForm: InspectionFormItem? = null,

    @field:SerializedName("app_created_at")
    val appCreatedAt: String? = null,
    @field:SerializedName("review_notes")
    val reviewNotes: String? = null,

    @field:SerializedName("attachment_paths")
    var attachmentPath: List<Photopath>? = null,

    @field:SerializedName("attachments")
    val attachments: List<AttachmentsAttributesItem>? = null
) : BaseResponse() {
    fun toInspectionItem(): InspectionItem {
        val string = JsonUtils.toJson(this)
        return JsonUtils.parseJson(string) as InspectionItem
    }
}