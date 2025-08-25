package com.pegdesk.android.model.retrofit

data class Manager(
    val email: String,
    val first_name: String,
    val id: String,
    val last_name: String,
    val photo_path: String,
    val photo_urls: PhotoUrls
)