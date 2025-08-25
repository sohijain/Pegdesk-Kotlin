package com.pegdesk.android.model.response

data class AssignedTo(
    val email: String,
    val first_name: String,
    val id: String,
    val last_name: String,
    val employee_id: String,
    val photo_urls: PhotoUrls
)