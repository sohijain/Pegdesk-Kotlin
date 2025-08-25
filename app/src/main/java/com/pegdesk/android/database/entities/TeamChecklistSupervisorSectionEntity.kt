package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class TeamChecklistSupervisorSectionEntity(
    @PrimaryKey
    val id: String,
    val team_checklist_supervisor_summary_id: String,
    val worker_id: String?,
    val scheduled_date: String?,
    val date_of_completed: String?,
    val completed: Boolean?,
    val comments: String?,
    val active_status: String,
    val created_at: String,
    val updated_at: String,
    val is_sync:Boolean
)
