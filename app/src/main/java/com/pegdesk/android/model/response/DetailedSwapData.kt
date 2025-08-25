package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.PhotoUrls
import com.pegdesk.android.model.response.Slot
import com.pegdesk.android.model.response.Slots

data class DetailedSwapData(

    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("reason")
    var reason: String? = null,
    @SerializedName("date")
    var date: String? = null,
    @SerializedName("status")
    var status: String? = null,
    @SerializedName("requesting_user_id")
    var requesting_user_id: String? = null,
    @SerializedName("swapped_user_id")
    var swapped_user_id: String? = null,
    @SerializedName("shift_defail_id_from")
    var shift_defail_id_from: String? = null,
    @SerializedName("shift_defail_id_to")
    var shift_defail_id_to: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null,
    @SerializedName("created_at")
    var created_at: String? = null,
    @SerializedName("updated_at")
    var updated_at: String? = null,
    @SerializedName("fromShiftDetails")
    var fromShiftDetails: FromShiftDetailsData2,
    @SerializedName("toShiftDetails")
    var toShiftDetails: ToShiftDetailsData2,
    @SerializedName("assignedUser")
    var assignedUser: AssignedUserData,
    @SerializedName("swappingWith")
    var swappingWith: SwappingData,
    @SerializedName("slot")
    var slot: Slot


)

data class FromShiftDetailsData2(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("date")
    var date: String? = null,
    @SerializedName("day")
    var day: String? = null,
    @SerializedName("shift_id")
    var shift_id: String? = null,
    @SerializedName("shift")
    var shift: ShiftData,
    @SerializedName("slot")
    var slot: Slot

)

data class ToShiftDetailsData2(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("date")
    var date: String? = null,
    @SerializedName("day")
    var day: String? = null,
    @SerializedName("shift_id")
    var shift_id: String? = null,
    @SerializedName("shift")
    var shift: ShiftData,
    @SerializedName("slot")
    var slot: Slot

)

data class ShiftData(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("start_date")
    var start_date: String? = null,
    @SerializedName("end_date")
    var end_date: String? = null,
    @SerializedName("start_time")
    var start_time: String? = null,
    @SerializedName("end_time")
    var end_time: String? = null,
    @SerializedName("user_id")
    var user_id: String? = null,
    @SerializedName("notes")
    var notes: String? = null,
    @SerializedName("assignedTo")
    var assignedTo: AssignedToData,
    @SerializedName("accounts")
    var accounts: ArrayList<AccountDatas>,
    @SerializedName("createdBy")
    var createdBy: createdBy,


)
