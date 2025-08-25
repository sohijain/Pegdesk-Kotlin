package com.pegdesk.android.model.pojo

import com.pegdesk.android.model.response.Account

data class AllShiftSlotTimeCardData(
    val accounts: List<Account>,
    val active_status: String,
    val assignedTo: AssignedTo,
    val breaks: List<Any>,
    val check_int_at: Any,
    val check_out_at: Any,
    val created_at: String,
    val date: String,
    val day: String,
    val feedback: Any,
    val id: Int,
    val is_meal_break: Boolean,
    val is_swap: Any,
    val is_time_card: Boolean,
    val overtime: Any,
    val penality: Any,
    val penality_reason: Any,
    val shift: Shift,
    val shiftDetailJobs: List<ShiftDetailJob>,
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