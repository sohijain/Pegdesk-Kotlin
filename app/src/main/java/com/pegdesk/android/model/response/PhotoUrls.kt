package com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class PhotoUrls(
    @SerializedName("original" ) var original : String? = null,
    @SerializedName("medium"   ) var medium   : String? = null,
    @SerializedName("small"    ) var small    : String? = null
)
