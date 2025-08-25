package com.pegdesk.android.model.response

import com.pegdesk.android.utils.capitalizeWords

data class Approver(
    val account_timezone: String,
    val email: String,
    val first_name: String,
    val id: String,
    val last_name: String,
    val photo_urls: PhotoUrls
)
{
    fun fullName():String{
        return "${first_name.capitalizeWords()} $last_name"
    }

}