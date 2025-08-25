package com.pegdesk.android.model.response

data class Leave(
    val account_id: String,
    val active_status: String,
    val created_at: String,
    val day_coverage: String,
    val department_id: String,
    val end_date: String,
    val end_time: String,
    val id: Int,
    val info: Any,
    val manager_id: String,
    val reject_reason: Any,
    val start_date: String,
    val start_time: String,
    val status: String,
    val time_duration: Any,
    val type: String,
    val updated_at: String,
    val user_id: String
)