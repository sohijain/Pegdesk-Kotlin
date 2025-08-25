package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.pojo.ShiftDetailJob

data class CorrectionsData(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("entity_id")
    var entity_id: String? = null,
    @SerializedName("entity_type")
    var entity_type: String? = null,
    @SerializedName("start_time")
    var start_time: String? = null,
    @SerializedName("end_time")
    var end_time: String? = null,
    @SerializedName("reason")
    var reason: String? = null,
    @SerializedName("time_card_correction_id")
    var time_card_correction_id: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null,
    @SerializedName("created_at")
    var created_at: String? = null,
    @SerializedName("updated_at")
    var updated_at: String? = null,
    @SerializedName("shiftDetailJob")
    var shiftDetailJobs: ShiftDetailJob? = null,
)