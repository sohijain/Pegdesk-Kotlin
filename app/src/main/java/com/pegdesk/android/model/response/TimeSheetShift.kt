package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.PhotoUrls

data class TimeSheetShift(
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
    @SerializedName("actual_minutes")
    var actual_minutes: String? = null

)