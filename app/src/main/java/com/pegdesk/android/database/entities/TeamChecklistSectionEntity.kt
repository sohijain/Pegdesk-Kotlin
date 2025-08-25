package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class TeamChecklistSectionEntity(
    @PrimaryKey
    val id: String,
    val team_checklist_id: String,
    val name: String,
    val checked_count: Int,
    val total_count: Int,
    val sort: Int,
    val active_status: String,
    val created_at: String,
    val updated_at: String,
)
