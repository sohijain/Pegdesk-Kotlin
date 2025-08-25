package com.pegdesk.android.model.response

data class ShiftDetailsData(
    val accounts: List<Account>,
    val active_status: String,
    val assignedTo: AssignedTo,
    val check_int_at: Any,
    val check_out_at: Any,
    val created_at: String,
    val date: String,
    val day: String,
    val id: Int,
    val is_swap: Any,
    val overtime: Any,
    val penality: Any,
    val shift: Shift,
    val slot: Slot,
    val shift_id: String,
    val status: String,
    val total_break_minutes: Any,
    val total_penality_minutes: Any,
    val total_rest_minutes: Any,
    val total_time: Any,
    val updated_at: String,
    val user_id: String,
    val waived: Any,
    val working_minutes: Any
)