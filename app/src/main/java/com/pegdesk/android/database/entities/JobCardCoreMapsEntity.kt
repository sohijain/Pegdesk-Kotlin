package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class JobCardCoreMapsEntity(
    @PrimaryKey
    val id: String,
    val job_core_maps_cards_id: String,
    val core_map_1: String,
    val core_map_2: String,
    val core_map_3: String,
    val core_map_4: String,
    val active_status: String,
    val created_at: String,
    val updated_at: String,

)
