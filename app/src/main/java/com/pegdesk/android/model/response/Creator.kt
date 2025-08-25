package com.pegdesk.android.model.response

data class Creator(
    val account_timezone: String,
    val email: String,
    val first_name: String,
    val id: String,
    val last_name: String,
    val photo_urls: PhotoUrls
)