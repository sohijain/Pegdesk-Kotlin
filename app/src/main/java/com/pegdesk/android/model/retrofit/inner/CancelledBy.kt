package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.retrofit.inner.PhotoUrls

data class CancelledBy(
    @SerializedName("id"               ) var id              : String?    = null,
    @SerializedName("first_name"       ) var firstName       : String?    = null,
    @SerializedName("last_name"        ) var lastName        : String?    = null,
    @SerializedName("account_timezone" ) var accountTimezone : String?    = null,
    @SerializedName("photo_urls"       )  val photoUrls: PhotoUrls? = null
)
{
    fun fullName(): String {
        return "${firstName} ${lastName}"
    }
}


