package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.pegdesk.android.model.response.PhotoUrls

data class FullFilmentManager(
    val email: String,
    val first_name: String,
    val id: String,
    val last_name: String,
    val photo_urls: PhotoUrls
)

{
    fun fullName(): String {
        return "${first_name} ${last_name}"
    }

}


