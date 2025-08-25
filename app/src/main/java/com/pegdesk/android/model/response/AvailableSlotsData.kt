package com.pegdesk.android.repository.com.pegdesk.android.model.response

data class AvailableSlotsData(
    val date: String,
    val day: String,
    val slots: List<AvailableSlot>,
)

data class AvailableSlot(
    val start: String,
    val end: String,
    val type: String,
    val id: String
)