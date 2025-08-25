package com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.Company

data class FrontLineSubTaskItem(
    val accepted_at: Any,
    val accepted_by_id: Any,
    val account_id: String,
    val active_status: String,
    val app_updated_on: Any,
    val cancelled_at: Any,
    val cancelled_by: Any,
    val category: Int,
    val category_id: Any,
    val chi_survey_response_id: Any,
    val chi_ticket: Boolean,
    val created_at: String,
    val due_on: String,
    val end_time: Any,
    val id: String,
    val inspection_id: Any,
    val isDeficient: Boolean,
    val line_item_id: Any,
    val message: String,
    val mode: String,
    val pegassure_feedback_id: Any,
    val platform: String,
    val priority: Int,
    val priority_ticket: Boolean,
    val `private`: Boolean,
    val private_ticket: Boolean,
    val raised_by_id: String,
    val region_id: Any,
    val resolved_by_id: Any,
    val schedule_task_id: String,
    val account: Account,
    val scheduleTask: ScheduleNewData,
    val section_id: Any,
    val start_time: Any,
    val status: String,
    val subject: String,
    val ticket_event_id: Any,
    val timezone_config_id: Any,
    val updated_at: String,
    val updated_by_id: Any,
    val updated_on: Any,
    val user_id: Any
)

data class ScheduleNewData (
    val id: String,
    val name: String,
    val start_date: String,
    val end_date: String,
    val company: Company
)