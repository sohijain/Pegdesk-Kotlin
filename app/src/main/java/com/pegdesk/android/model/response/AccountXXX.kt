package com.pegdesk.android.model.response

data class AccountXXX(
    val account_number: String,
    val company_associated: Boolean,
    val generic_url: String,
    val id: String,
    val name: String,
    val photo_urls: PhotoUrls
)