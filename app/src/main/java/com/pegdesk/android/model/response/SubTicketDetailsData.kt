package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.response.Attachments
import com.pegdesk.android.model.response.CommentsAttributes
import com.pegdesk.android.model.retrofit.CreateCommentItem
import com.pegdesk.android.model.retrofit.CreateCommentResponse
import com.pegdesk.android.model.retrofit.inner.AccountsInfoItem
import com.pegdesk.android.model.retrofit.inner.AttachmentsAttributesItem
import com.pegdesk.android.model.retrofit.inner.CommentAttributeItem
import com.pegdesk.android.model.retrofit.inner.UserItem


data class SubTicketDetailsData(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("region_id")
    var region_id: String? = null,
    @SerializedName("account_id")
    var account_id: String? = null,
    @SerializedName("category")
    var category: String? = null,
    @SerializedName("private")
    var private: String? = null,
    @SerializedName("subject")
    var subject: String? = null,
    @SerializedName("due_on")
    var due_on: Boolean? = null,
    @SerializedName("priority")
    var priority: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null,
    @SerializedName("created_at")
    var created_at: String? = null,
    @SerializedName("updated_at")
    var updated_at: String? = null,
    @SerializedName("user_id")
    var user_id: String? = null,
    @SerializedName("raised_by_id")
    var raised_by_id: String? = null,
    @SerializedName("inspection_id")
    var inspection_id: String? = null,
    @SerializedName("status")
    var status: String? = null,
    @SerializedName("start_time")
    var start_time: String? = null,
    @SerializedName("end_time")
    var end_time: String? = null,
    @SerializedName("category_id")
    var category_id: String? = null,
    @SerializedName("isDeficient")
    var isDeficient: String? = null,
    @SerializedName("section_id")
    var section_id: String? = null,
    @SerializedName("timezone_config_id")
    var timezone_config_id: String? = null,
    @SerializedName("mode")
    var mode: String? = null,
    @SerializedName("private_ticket")
    var private_ticket: String? = null,
    @SerializedName("chi_ticket")
    var chi_ticket: String? = null,
    @SerializedName("chi_survey_response_id")
    var chi_survey_response_id: String? = null,
    @SerializedName("line_item_id")
    var line_item_id: String? = null,
    @SerializedName("platform")
    var platform: String? = null,
    @SerializedName("resolved_by_id")
    var resolved_by_id: String? = null,
    @SerializedName("pegassure_feedback_id")
    var pegassure_feedback_id: String? = null,
    @SerializedName("priority_ticket")
    var priority_ticket: String? = null,
    @SerializedName("accepted_at")
    var accepted_at: String? = null,
    @SerializedName("accepted_by_id")
    var accepted_by_id: String? = null,
    @SerializedName("updated_on")
    var updated_on: String? = null,
    @SerializedName("updated_by_id")
    var updated_by_id: String? = null,
    @SerializedName("ticket_event_id")
    var ticket_event_id: String? = null,
    @SerializedName("cancelled_by")
    var cancelled_by: String? = null,
    @SerializedName("cancelled_at")
    var cancelled_at: String? = null,
    @SerializedName("schedule_task_id")
    var schedule_task_id: String? = null,
    @SerializedName("skills")
    var skills: ArrayList<SkilsData>? = null,
    @SerializedName("scheduleTask")
    var scheduleTask: ScheduleTaskData? = null,
    @SerializedName("attachments")
    var attachments: ArrayList<AttachmentsAttributesItem>? = null,
    @SerializedName("assigned_to")
    var assigned_to: AssignedToData? = null,
    @SerializedName("requestor_user")
    var requestor_user: RequestorUserData? = null,
    @field:SerializedName("account")
    var accountInfo: Accounts? = null,

    @field:SerializedName("comments")
    var commentsAttributes: List<CreateCommentItem>? = null,

    ):BaseResponse()