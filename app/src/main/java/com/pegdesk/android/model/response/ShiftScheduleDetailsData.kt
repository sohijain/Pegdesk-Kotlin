package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.pojo.ShiftDetailJob
import com.pegdesk.android.model.response.Slot

data class ShiftScheduleDetailsData(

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
    var working_minutes: Int? = null,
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
    @SerializedName("accounts")
    var accounts: ArrayList<AccountDatas>? = null,
    @SerializedName("assignedTo")
    var assignedTo: assignedTo,
    @SerializedName("shift")
    var shift: ShiftData,
    @SerializedName("breaks")
    var breaks: ArrayList<BreaksData>? = null,
    @SerializedName("shiftDetailJobs")
    var shiftDetailJobs: ArrayList<ShiftDetailJob>? = null,
    @SerializedName("tickets")
    var tickets: ArrayList<ShiftTicketData>? = null,
    @SerializedName("faceLogs")
    var faceLogs: ArrayList<FaceLogsData>? = null,
    @SerializedName("complaints")
    var complaints: ArrayList<ExceptionComplaintData>? = null,
    @SerializedName("createdBy")
    var createdBy: CreatedByData,
    @SerializedName("slot")
    var slot: Slot


) {
    class ExceptionComplaintData {
        @SerializedName("id")
        var id: Int? = null
        @SerializedName("entity_id")
        var entity_id: String? = null
        @SerializedName("entity_type")
        var entity_type: String? = null
        @SerializedName("minutes")
        var minutes: String? = null
        @SerializedName("reason")
        var reason: String? = null
        @SerializedName("shift_detail_id")
        var shift_detail_id: String? = null
        @SerializedName("active_status")
        var active_status: String? = null
        @SerializedName("created_at")
        var created_at: String? = null
        @SerializedName("updated_at")
        var updated_at: String? = null
        @SerializedName("status")
        var status: String? = null
        @SerializedName("description")
        var description: String? = null
        @SerializedName("exception_type")
        var exception_type: String? = null
    }
}