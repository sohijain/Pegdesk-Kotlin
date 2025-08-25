package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date
@Entity
data class TeamCheckListSupervisorEntity(
    @PrimaryKey
    val id: String,
    val user_id: String?,
    val supervisor_id: String,
    val manager_id: String,
    val company_id: String,
    val month: Int,
    val year: String,
    val account_id:String,
    val active_status:String,
    val created_at: String,
    val updated_at: String,
    val is_sync:Boolean,
)
