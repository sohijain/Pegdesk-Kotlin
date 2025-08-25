package com.pegdesk.android.model.response

data class Availability(
    val available: Boolean,
    val day: String,
    val end_time: String,
    val start_time: String
)