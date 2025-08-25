package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class CurrentTicketData(

    @SerializedName("id")
    val id: Int?,
    @SerializedName("region_id")
    val region_id: String?= null,
    @SerializedName("account_id")
    val account_id: String?= null,
    @SerializedName("category")
    val category: String?= null,
    @SerializedName("private")
    val private: String?= null,
    @SerializedName("subject")
    val subject: String?= null,
    @SerializedName("message")
    val message: String?= null,
    @SerializedName("due_on")
    val due_on: String? = null,
    @SerializedName("priority")
    val priority: String? = null,
    @SerializedName("active_status")
    val active_status: String? = null,
    @SerializedName("created_at")
    val created_at: String? = null,
    @SerializedName("updated_at")
    val updated_at: String? = null,
    @SerializedName("user_id")
    val user_id: String? = null,
    @SerializedName("raised_by_id")
    val raised_by_id: String? = null,
    @SerializedName("inspection_id")
    val inspection_id: String? = null,
    @SerializedName("status")
    val status: String? = null,
    @SerializedName("start_time")
    val start_time: String? = null,
    @SerializedName("end_time")
    val end_time: String? = null,
    @SerializedName("category_id")
    val category_id: String? = null,
    @SerializedName("isDeficient")
    val isDeficient: String? = null,
    @SerializedName("section_id")
    val section_id: String? = null,
    @SerializedName("timezone_config_id")
    val timezone_config_id: String? = null,
    @SerializedName("mode")
    val mode: String? = null,
    @SerializedName("private_ticket")
    val private_ticket: String? = null,
    @SerializedName("chi_ticket")
    val chi_ticket: String? = null,
    @SerializedName("chi_survey_response_id")
    val chi_survey_response_id: String? = null,
    @SerializedName("line_item_id")
    val line_item_id: String? = null,
    @SerializedName("platform")
    val platform: String? = null,
    @SerializedName("resolved_by_id")
    val resolved_by_id: String? = null,
    @SerializedName("pegassure_feedback_id")
    val pegassure_feedback_id: String? = null,
    @SerializedName("priority_ticket")
    val priority_ticket: String? = null,
    @SerializedName("accepted_at")
    val accepted_at: String? = null,
    @SerializedName("accepted_by_id")
    val accepted_by_id: String? = null,
    @SerializedName("ticket_event_id")
    val ticket_event_id: String? = null,
    @SerializedName("cancelled_by")
    val cancelled_by: String? = null,
    @SerializedName("cancelled_at")
    val cancelled_at: String? = null,
    @SerializedName("app_updated_on")
    val app_updated_on: String? = null,
    @SerializedName("updated_on")
    val updated_on: String? = null,
    @SerializedName("updated_by_id")
    val updated_by_id: String? = null,
    @SerializedName("schedule_task_id")
    val schedule_task_id: String? = null,
    @SerializedName("WO_number")
    val WO_number: String? = null,
    @SerializedName("additional_job")
    val additional_job: String? = null,
    @SerializedName("external_ticket_id")
    val external_ticket_id: String? = null,
    @SerializedName("external")
    val external: String? = null,
    @SerializedName("account")
    val account: AccountDatas,
    @SerializedName("scheduleTask")
    val scheduleTask: ScheduleTaskTicketData,
    @SerializedName("attachments")
    val attachments: ArrayList<CurrentTicketAttachmentData>,
    @SerializedName("assigned_to")
    val assigned_to: AssignedToData
)