package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.PhotoUrls

data class Presigned (
    @SerializedName("presigned_url")
    var presigned_url : String ?=null,
    @SerializedName("attachment_path")
    var attachment_path : String?=null,
    @SerializedName("full_attachment_url")
    var full_attachment_url : String?=null,
    @SerializedName("photo_urls")
    var photo_urls : PhotoUrls

)