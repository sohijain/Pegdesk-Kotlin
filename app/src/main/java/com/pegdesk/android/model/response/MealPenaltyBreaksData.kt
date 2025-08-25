package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class MealPenaltyBreaksData(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("type")
    var type: String? = null,
    @SerializedName("start")
    var start: String? = null,
    @SerializedName("end")
    var end: String? = null,
    @SerializedName("total_minutes")
    var total_minutes: String? = null,
    @SerializedName("shift_detail_id")
    var shift_detail_id: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null,
    @SerializedName("created_at")
    var created_at: String? = null,
    @SerializedName("updated_at")
    var updated_at: String? = null,
    @SerializedName("expected_start")
    var expected_start: String? = null,
    @SerializedName("expected_end")
    var expected_end: String? = null,
    @SerializedName("penalty")
    var penalty: String? = null,
    @SerializedName("reason")
    var reason: String? = null,
    @SerializedName("missed")
    var missed: String? = null,
    @SerializedName("waived")
    var waived: String? = null
)