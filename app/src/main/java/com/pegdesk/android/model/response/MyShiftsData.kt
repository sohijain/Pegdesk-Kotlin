package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.app.immortal.models.Break
import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.pojo.ShiftDetailJob
import com.pegdesk.android.model.response.PhotoUrls
import com.pegdesk.android.model.response.Slot

data class MyShiftsData(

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
    @SerializedName("is_time_card")
    var is_time_card: String? = null,
    @SerializedName("accounts")
    var accounts: ArrayList<Accounts>,
    @SerializedName("assignedTo")
    var assignedTo: AssignedToData,
    @SerializedName("shift")
    var shift: ShiftData,
    @SerializedName("breaks")
    var breaks: ArrayList<Break>,
    @SerializedName("complaints")
    var complaints: ArrayList<ShiftScheduleDetailsData.ExceptionComplaintData>? = null,
    @SerializedName("shiftDetailJobs")
    var shiftDetailJobs: List<ShiftDetailJob>,
    @SerializedName("slot")
    var slot: Slot
)
