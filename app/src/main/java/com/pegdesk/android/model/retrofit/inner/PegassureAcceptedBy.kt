package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName

data class PegassureAcceptedBy(
    @field:SerializedName("id")
    val id: Int? = null,

    @field:SerializedName("first_name")
    val firstName: String? = null,

    @field:SerializedName("last_name")
    val lastName: String? = null,

    @field:SerializedName("account_timezone")
    val accountTimezone: String? = null,


    @field:SerializedName("photo_urls")
    val photoUrls: PhotoUrls? = null,

    )

{
    fun fullName(): String {
        return "${firstName} ${lastName}"
    }
}


