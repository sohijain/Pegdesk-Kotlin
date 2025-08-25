package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.PhotoUrls

data class AssignedToData(
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("first_name")
    var first_name: String? = null,
    @SerializedName("last_name")
    var last_name: String? = null,
    @SerializedName("email")
    var email: String? = null,
    @SerializedName("timezone")
    var timezone: String? = null,
    @SerializedName("photo_urls")
    var photo_urls: PhotoUrls
)