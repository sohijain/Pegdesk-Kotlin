package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.PhotoUrls

data class InspectionFormData(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("name")
    var name: String? = null,
    @SerializedName("form_category")
    var form_category: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null,
    @SerializedName("created_at")
    var created_at: String? = null,
    @SerializedName("updated_at")
    var updated_at: String? = null,
    @SerializedName("private")
    var private: String? = null,
    @SerializedName("mode")
    var mode: String? = null,
    @SerializedName("hidden_value")
    var hidden_value: String? = null,
    @SerializedName("hidden_status")
    var hidden_status: String? = null,
    @SerializedName("inventory")
    var inventory: String? = null,
    @SerializedName("department_id")
    var department_id: String? = null,
    @SerializedName("criteria")
    var criteria: String? = null,
    @SerializedName("criteria_id")
    var criteria_id: String? = null
)
