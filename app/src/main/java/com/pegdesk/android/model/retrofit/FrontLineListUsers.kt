package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.ScanModel

data class FrontLineListUsers(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("role")
    val role: String? = null,
    @SerializedName("email")
    val email: String? = null,
    @SerializedName("first_name")
    var firstName: String? = null,
    @SerializedName("last_name")
    val lastName: String? = null,
    @SerializedName("active_status")
    val activeStatus: String? = null,
    val photo_urls: ScanModel.FrontlineTask.User.DefaultAccount.PhotoUrls?=null
)
