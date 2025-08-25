package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.PhotoUrls

data class OverrideAvailabilityRequestData(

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
    @SerializedName("created_by")
    var created_by: String? = null,
    @SerializedName("created_at")
    var created_at: String? = null,
    @SerializedName("updated_at")
    var updated_at: String? = null,
    @SerializedName("approver_id")
    var approver_id: String? = null,
    @SerializedName("is_overwrite")
    var is_overwrite: String? = null,
    @SerializedName("status")
    var status: String? = null,
    @SerializedName("createdBy")
    var createdBy: CreatedByData,
    @SerializedName("approver")
    var approver: ApproverData

)

data class ApproverData(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("first_name")
    var first_name: String? = null,
    @SerializedName("last_name")
    var last_name: String? = null,
    @SerializedName("email")
    var email: String? = null,
    @SerializedName("photo_urls")
    var photo_urls: PhotoUrls
)
