package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class ComplaintData(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("entity_id")
    var entity_id: String? = null,
    @SerializedName("entity_type")
    var entity_type: String? = null,
    @SerializedName("minutes")
    var minutes: String? = null,
    @SerializedName("reason")
    var reason: String? = null,
    @SerializedName("shift_detail_id")
    var shift_detail_id: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null,
    @SerializedName("created_at")
    var created_at: String? = null,
    @SerializedName("updated_at")
    var updated_at: String? = null
)