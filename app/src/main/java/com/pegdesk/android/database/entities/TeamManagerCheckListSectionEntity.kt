package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.pegdesk.android.database.entities.AccountInfoEntity
import com.pegdesk.android.database.entities.UserEntity


@Entity
data class TeamManagerCheckListSectionEntity(
    @PrimaryKey
    val id:String,
    val team_checklist_manager_summary_id:String,
    val supervisor_id :String,
    val cleaning_workers:Int,
    val team_checklist_completed: Int?,
    val completed: Int?,
    val account_id: String,
    val active_status: String,
    val created_at: String,
    val updated_at: String
)
