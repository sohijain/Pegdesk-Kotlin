package com.pegdesk.android.model.response

data class ShiftX(
    val end_date: String,
    val end_time: String,
    val id: Int,
    val notes: String,
    val start_date: String,
    val start_time: String,
    val user_id: String
)