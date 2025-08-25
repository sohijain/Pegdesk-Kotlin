package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.PhotoUrls
import com.pegdesk.android.model.response.Slot

data class AllShiftData(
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
    @SerializedName("notes")
    var notes: String? = null,
    @SerializedName("status")
    var status: String? = null,
    @SerializedName("user_id")
    var user_id: String? = null,
    @SerializedName("created_by")
    var created_by: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null,
    @SerializedName("created_at")
    var created_at: String? = null,
    @SerializedName("updated_at")
    var updated_at: String? = null,
    @SerializedName("assignedTo")
    var assignedTo: assignedTo,
    @SerializedName("createdBy")
    var createdBy: createdBy,
    @SerializedName("accounts")
    var accounts: ArrayList<AccountDatas>,
    @SerializedName("slots")
    var slots: ArrayList<Slot>

)

data class assignedTo(
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("first_name")
    var first_name: String? = null,
    @SerializedName("last_name")
    var last_name: String? = null,
    @SerializedName("email")
    var email: String? = null,
    @SerializedName("photo_urls")
    var photo_urls: PhotoUrls
)

data class createdBy(
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("first_name")
    var first_name: String? = null,
    @SerializedName("last_name")
    var last_name: String? = null,
    @SerializedName("email")
    var email: String? = null,
    @SerializedName("photo_urls")
    var photo_urls: PhotoUrls
)