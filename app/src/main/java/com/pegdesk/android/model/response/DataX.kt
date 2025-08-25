package com.pegdesk.android.model.response

data class DataX(
    val availability: List<Availability>,
    val end_date: String,
    val start_date: String
)