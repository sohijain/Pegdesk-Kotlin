package com.pegdesk.android.model.pojo

import com.pegdesk.android.model.response.PhotoUrls

data class AssignedTo(
    val email: String,
    val first_name: String,
    val id: String,
    val last_name: String,
    val photo_urls: PhotoUrls
)