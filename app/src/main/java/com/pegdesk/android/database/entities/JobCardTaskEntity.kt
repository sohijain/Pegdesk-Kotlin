package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class JobCardTaskEntity(
    @PrimaryKey
    val id:String,
    val job_core_maps_cards_id: String,
    val shift_length: String?,
    val detail_time: String?,
    val friday_project_time: String?,
    val routine_time_3c: String?,
    val routine_time_4c: String?,
    val active_status: String,
    val created_at: String,
    val updated_at: String


)
