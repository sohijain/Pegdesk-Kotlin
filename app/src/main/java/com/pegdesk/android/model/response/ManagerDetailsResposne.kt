package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.PhotoUrls

data class ManagerDetailsResposne(
    @SerializedName("id"            ) var id           : String?    = null,
    @SerializedName("role"          ) var role         : String?    = null,
    @SerializedName("email"         ) var email        : String?    = null,
    @SerializedName("first_name"    ) var firstName    : String?    = null,
    @SerializedName("last_name"     ) var lastName     : String?    = null,
    @SerializedName("active_status" ) var activeStatus : String?    = null,
    @SerializedName("photo_urls"    ) var photoUrls    : PhotoUrls? = PhotoUrls()
)
{
    fun fullName(): String {
        return "${firstName} ${lastName}"
    }
}
