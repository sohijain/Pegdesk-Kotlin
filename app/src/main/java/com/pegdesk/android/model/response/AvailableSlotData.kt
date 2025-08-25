package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class AvailableSlotData(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("start")
    var start: String? = null,
    @SerializedName("end")
    var end: String? = null,
    @SerializedName("availability_id")
    var availability_id: String? = null,
    @SerializedName("is_overwritten")
    var is_overwritten: String? = null,
    @SerializedName("overwrite_data")
    var overwrite_data: OvernightData
)

data class OvernightData(
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("start")
    var start: String? = null,
    @SerializedName("end")
    var end: String? = null,
    @SerializedName("type")
    var type: String? = null

)