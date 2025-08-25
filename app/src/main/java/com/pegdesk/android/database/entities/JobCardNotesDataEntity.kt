package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class JobCardNotesDataEntity(
    @PrimaryKey
    val id: String,
    val job_core_maps_cards_core_maps_id: String,
    val notes_1: String,
    val notes_2: String,
    val notes_3: String,
    val notes_4: String,
    val active_status: String,
    val created_at: String,
    val updated_at: String
)
