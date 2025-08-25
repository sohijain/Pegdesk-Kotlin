package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class GetAvailabilitySlotsData(

    @SerializedName("id")
    var id : Int? = null,
    @SerializedName("start_date")
    var start_date :String? = null,
    @SerializedName("end_date")
    var end_date :String? = null,
    @SerializedName("day")
    var day :String? = null,
    @SerializedName("available")
    var available :String? = null,
    @SerializedName("user_id")
    var user_id :String? = null,
    @SerializedName("created_by")
    var created_by :String? = null,
    @SerializedName("created_at")
    var created_at :String? = null,
    @SerializedName("updated_at")
    var updated_at :String? = null,
    @SerializedName("timezone")
    var timezone :String? = null,
    @SerializedName("dst")
    var dst :String? = null,
    @SerializedName("slots")
    var slots :ArrayList<AvailableSlotData>

)