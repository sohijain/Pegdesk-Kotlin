package com.pegdesk.android.model.response

data class Break(
    val end: String,
    val expected_end: String,
    val expected_start: String,
    val id: String,
    val start: String,
    val type: String
)