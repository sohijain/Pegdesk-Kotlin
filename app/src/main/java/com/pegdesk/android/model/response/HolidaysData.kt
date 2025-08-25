package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.PhotoUrls

data class HolidaysData(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("holiday_reason")
    var holiday_reason: String? = null,
    @SerializedName("holiday_date")
    var holiday_date: String? = null,
    @SerializedName("is_recurring")
    var is_recurring: String? = null,
    @SerializedName("created_at")
    var created_at: String? = null,
    @SerializedName("updated_at")
    var updated_at: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null
)
