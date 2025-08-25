package com.pegdesk.android.model.response

data class CreateDailyItems(
    val comments: String,
    val count: String,
    val date: String,
    val item: String,
    val location: String,
    val shift_time: String,
    val specialist: String
)