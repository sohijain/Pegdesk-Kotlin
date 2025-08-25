package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.app.immortal.models.shiftDetailJobs
import com.google.gson.annotations.SerializedName

data class ClockOutData(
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
    @SerializedName("is_meal_break")
    var is_meal_break: String? = null,
    @SerializedName("penality_reason")
    var penality_reason: String? = null,
    @SerializedName("feedback")
    var feedback: String? = null,
    @SerializedName("breaks")
    var breaks: ArrayList<BreaksData>,
    @SerializedName("shift")
    var shift: ShiftData,
    @SerializedName("complaints")
    var complaints: ArrayList<ComplaintData>,
    @SerializedName("shiftDetailJobs")
    val shiftDetailJobs: ArrayList<shiftDetailJobs>,
    @SerializedName("accounts")
    val accounts: ArrayList<AccountDatas>,
    @SerializedName("timecards")
    var timecards: ArrayList<String>

)