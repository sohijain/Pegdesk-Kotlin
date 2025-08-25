package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class JobCardLineItemEntity(
    @PrimaryKey
    val id: String,
    val job_core_maps_cards_sections_id: String,
    val time: String,
    val notes: String,
    val active_status: String,
    val created_at: String,
    val updated_at: String,
    val sort: Int


)
