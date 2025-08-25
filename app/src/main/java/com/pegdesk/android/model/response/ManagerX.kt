package com.pegdesk.android.model.response

data class ManagerX(
    val email: String,
    val first_name: String,
    val id: String,
    val last_name: String,
    val photo_path: String,
    val photo_urls: PhotoUrlsX
)