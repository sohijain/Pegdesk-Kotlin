package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class AvailabilityData(

    @SerializedName("id")
    var id: String? = null,
    @SerializedName("start_time")
    var start_time: String? = null,
    @SerializedName("end_time")
    var end_time: String? = null,
    @SerializedName("day")
    var day: String? = null,
    @SerializedName("available")
    var available: String? = null,

)