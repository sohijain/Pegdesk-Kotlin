package com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class Attachments(

    @SerializedName("id"         ) var id        : String?    = null,
    @SerializedName("photo_urls" ) var photoUrls : PhotoUrls? = PhotoUrls()
)
