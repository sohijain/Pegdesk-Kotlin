package com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.response.EscalationTicketDetails
import com.pegdesk.android.model.response.PegassureFeedback
import com.pegdesk.android.model.retrofit.inner.*
import com.pegdesk.android.utils.JsonUtils

data class TicketDetailResponse(
    @field:SerializedName("private")
    val jsonMemberPrivate: Boolean? = null,

    @field:SerializedName("line_item_id")
    val lineItemId: Any? = null,

    @field:SerializedName("subject")
    val subject: String? = null,

    @field:SerializedName("created_at")
    val createdAt: String? = null,

    @field:SerializedName("requestor_user")
    val requestorUser: UserItem? = null,

    @field:SerializedName("due_on")
    val dueOn: String? = null,

    @field:SerializedName("platform")
    val platform: String? = null,

    @field:SerializedName("mode")
    val mode: String? = null,

    @field:SerializedName("updated_at")
    val updatedAt: String? = null,

    @field:SerializedName("category_id")
    val categoryId: String? = null,

    @field:SerializedName("section_id")
    val sectionId: Any? = null,

    @field:SerializedName("ticket_created_for_inspection")
    val ticketCreatedForInspection: Boolean? = null,

    @field:SerializedName("priority_ticket")
    val priorityTicket:Boolean?=null,

    @field:SerializedName("pegassure_feedback_id")
    val pegassureFeedbackId:String?=null,

    @field:SerializedName("inspection_id")
    val inspectionId: String? = null,

    @field:SerializedName("elapsed_days")
    val elapsedDays: Int? = null,

    @field:SerializedName("id")
    val id: String? = null,

    @field:SerializedName("raised_by_id")
    val raisedById: String? = null,

    @field:SerializedName("chi_survey_response_id")
    val chiSurveyResponseId: Any? = null,

    @field:SerializedName("timezone_config_id")
    val timezoneConfigId: Any? = null,

    @field:SerializedName("chi_ticket")
    val chiTicket: Boolean? = null,

    @field:SerializedName("private_ticket")
    val privateTicket: Boolean? = null,

    @field:SerializedName("region_id")
    val regionId: Any? = null,

    @field:SerializedName("end_time")
    val endTime: String? = null,

    @field:SerializedName("emails_sent_to_count")
    val emailsSentToCount: Int? = null,

    @field:SerializedName("isDeficient")
    val isDeficient: Boolean? = null,

    @field:SerializedName("comments_attributes")
    val commentsAttributes: List<CommentAttributeItem>? = null,

    @field:SerializedName("priority")
    val priority: String? = null,

    @field:SerializedName("start_time")
    val startTime: String? = null,

    @field:SerializedName("account_id")
    val accountId: String? = null,

    @field:SerializedName("active_status")
    val activeStatus: String? = null,

    @field:SerializedName("user_id")
    val userId: String? = null,

    @field:SerializedName("attachments_attributes")
    val attachmentsAttributes: List<AttachmentsAttributesItem>? = null,

    @field:SerializedName("category")
    val category: Category? = null,

    @field:SerializedName("user")
    val user: UserItem? = null,

    @field:SerializedName("account")
    val accountInfo: AccountsInfoItem? = null,

    @field:SerializedName("status")
    val status: String? = null,
    @SerializedName("accepted_by")
    val acceptedby: PegassureAcceptedBy? = null,

    @SerializedName("resolved_user")
    val resolvedUser: PegassureAcceptedBy? = null,

    @field:SerializedName("history")
    var historyInfo: ArrayList<HistoryInfoItem>? = null,

    @field:SerializedName("accepted_at")
    val acceptedAt: String? = null,

    @field:SerializedName("pegassure_feedback")
var pegassureFeedback  : PegassureFeedback?=null)
    : BaseResponse() {
    fun toTicketItem():TicketItem {
        val string = JsonUtils.toJson(this)
        return JsonUtils.parseJson(string) as TicketItem
    }
}
