package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class TeamChecklistLineItemEntity(
    @PrimaryKey
    val id: String,
    val team_checklist_section_id: String,
    val name: String,
    val sort: Int,
    val active_status: String,
    val created_at: String,
    val updated_at: String,
    val is_checked: Boolean
)