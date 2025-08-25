package com.pegdesk.android.model.response

data class Shift(
    val end_date: String,
    val end_time: String,
    val id: Int,
    val notes: String,
    val start_date: String,
    val start_time: String,
    val user_id: String
)

data class Slot(
    val id: String,
    val start: String,
    val end: String,
    val is_overnight: String,
    val shift_id: String
)