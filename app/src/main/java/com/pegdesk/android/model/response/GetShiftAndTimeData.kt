package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.Slot

data class GetShiftAndTimeData(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("date")
    var date: String? = null,
    @SerializedName("day")
    var day: String? = null,
    @SerializedName("check_int_at")
    var check_int_at: String? = null,
    @SerializedName("check_out_at")
    var check_out_at: String? = null,
    @SerializedName("total_break_minutes")
    var total_break_minutes: String? = null,
    @SerializedName("total_rest_minutes")
    var total_rest_minutes: String? = null,
    @SerializedName("total_penality_minutes")
    var total_penality_minutes: String? = null,
    @SerializedName("working_minutes")
    var working_minutes: String? = null,
    @SerializedName("overtime")
    var overtime: String? = null,
    @SerializedName("total_time")
    var total_time: String? = null,
    @SerializedName("status")
    var status: String? = null,
    @SerializedName("is_swap")
    var is_swap: String? = null,
    @SerializedName("penality")
    var penality: String? = null,
    @SerializedName("waived")
    var waived: String? = null,
    @SerializedName("user_id")
    var user_id: String? = null,
    @SerializedName("shift_id")
    var shift_id: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null,
    @SerializedName("created_at")
    var created_at: String? = null,
    @SerializedName("updated_at")
    var updated_at: String? = null,
    @SerializedName("assignedTo")
    var assignedTo: assignedTo,
    @SerializedName("accounts")
    var accounts: ArrayList<AccountDatas>,
    @SerializedName("slot")
    var slot: Slot
)

data class Shift(
    val id: Int,
    val start_date: String,
    val end_date: String,
    val start_time: String,
    val end_time: String,
    val notes: String,
    val status: Any?,
    val user_id: String,
    val created_by: String,
    val active_status: String,
    val created_at: String,
    val updated_at: String
)