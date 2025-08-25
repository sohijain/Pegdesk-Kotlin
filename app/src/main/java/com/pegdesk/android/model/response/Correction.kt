package com.pegdesk.android.model.response

data class Correction(
    val active_status: String,
    val created_at: String,
    val end_time: String,
    val entity_id: Int,
    val entity_type: String,
    val id: Int,
    val reason: String,
    val start_time: String,
    val time_card_correction_id: String,
    val updated_at: String
)