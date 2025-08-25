package com.pegdesk.android.model.response

data class Availabilitys(
    val available: Boolean,
    val day: String,
    val end_date: String,
    val start_date :String,
    val end_time: String,
    val id: Int,
    val start_time: String,
    val date: String,
    val timezone: String,
    val dst: String,
    val slots: List<Slots>
)

data class Slots(
    val id: String,
    val start: String,
    val end: String,
    val is_overnight: String,
    val shift_id: String,
    val availability_id: String,
    val minutes: String,
    val leave_id: String,
    val swap_id: String,
    val active_status: String,
    val created_at: String,
    val updated_at: String
)