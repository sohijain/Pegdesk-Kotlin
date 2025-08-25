package com.pegdesk.android.model.pojo

data class Shift(
    val actual_minutes: Int,
    val end_date: String,
    val end_time: String,
    val id: Int,
    val notes: String,
    val start_date: String,
    val start_time: String,
    val user_id: String
)