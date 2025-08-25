package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.Slot
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase.DetailedShiftStatusActivity

data class ShiftListsData(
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
    var overtime: Int? = null,
    @SerializedName("total_time")
    var total_time: Int? = null,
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
    @SerializedName("breaks")
    var breaks: ArrayList<BreaksData>,
    @SerializedName("slot")
    var slot: Slot,
    @SerializedName("complaints")
var complaints: ArrayList<ShiftScheduleDetailsData.ExceptionComplaintData>,
)
