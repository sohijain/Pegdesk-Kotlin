package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.Attachments
import com.pegdesk.android.model.response.PhotoUrls
import com.pegdesk.android.model.retrofit.inner.AttachmentsAttributesItem

data class LeaveDetailsData(
    @SerializedName("success")
    var success: Boolean? = null,
    @SerializedName("data")
    var data: Data? = null
)

data class Data(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("type")
    var type: String? = null,
    @SerializedName("day_coverage")
    var day_coverage: String? = null,
    @SerializedName("start_date")
    var start_date: String? = null,
    @SerializedName("start_time")
    var start_time: String? = null,
    @SerializedName("end_date")
    var end_date: String? = null,
    @SerializedName("end_time")
    var end_time: String? = null,
    @SerializedName("status")
    var status: String? = null,
    @SerializedName("time_duration")
    var time_duration: String? = null,
    @SerializedName("manager_id")
    var manager_id: String? = null,
    @SerializedName("user_id")
    var user_id: String? = null,
    @SerializedName("department_id")
    var department_id: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null,
    @SerializedName("created_at")
    var created_at: String? = null,
    @SerializedName("updated_at")
    var updated_at: String? = null,
    @SerializedName("info")
    var info: String? = null,
    @SerializedName("manager")
    var manager: Managers? = null,
    @SerializedName("reject_reason")
    var reject_reason: String? = null,
    @SerializedName("user")
    var user: Users? = null,
    @SerializedName("department")
    var department: Department? = null,
    @SerializedName("account")
    var account: Accounts? = null,
    @SerializedName("attachments")
    var attachments: ArrayList<AttachmentsAttributesItem>

)

data class Managers(
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("first_name")
    var first_name: String? = null,
    @SerializedName("last_name")
    var last_name: String? = null,
    @SerializedName("email")
    var email: String? = null
)

data class Users(
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("first_name")
    var first_name: String? = null,
    @SerializedName("last_name")
    var last_name: String? = null,
    @SerializedName("email")
    var email: String? = null,
    @SerializedName("photo_path")
    var photo_path: String? = null,
    @SerializedName("photo_urls")
    var photo_urls: PhotoUrls
)

data class Department(
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("name")
    var name: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null
)

data class Accounts(
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null,
    @SerializedName("account_number")
    var account_number: String? = null,
    @SerializedName("timezone")
    var timezone: String? = null,
    @SerializedName("name")
    var name: String? = null,
    @SerializedName("address")
    var address: AddressData
)
