package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.PhotoUrls

data class CorrectionsEmployeeData(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("first_name")
    var first_name: String? = null,
    @SerializedName("last_name")
    var last_name: String? = null,
    @SerializedName("email")
    var email: String? = null,
    @SerializedName("employee_id")
    var employeeId:String?=null,
    @SerializedName("photo_path")
    var photo_path: String? = null,
    @SerializedName("photo_urls")
    var photo_urls: PhotoUrls
)