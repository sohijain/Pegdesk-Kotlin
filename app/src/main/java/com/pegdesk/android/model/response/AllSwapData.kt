package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class AllSwapData(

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
    @SerializedName("assignedUser")
    var assignedUser: AssignedUserData,
    @SerializedName("fromShiftDetails")
    var fromShiftDetails: FromShiftDetailsData,
    @SerializedName("swappingWith")
    var swappingWith: SwappingData,
    @SerializedName("toShiftDetails")
    var toShiftDetails: ToShiftDetailsData

)
