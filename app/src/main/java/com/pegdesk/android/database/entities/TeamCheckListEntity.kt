package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class TeamCheckListEntity(
    @PrimaryKey
    val id: String,
    val user_id: String?,
    val account_id: String,
    val employee_id: String?,
    val conducted_by: String,
    val date: String,
    val specialist: String,
    val comments: String,
    val score: Int,
    val score_of: Int,
    val percentage: Double,
    val goal: String,
    val location: String,
    val active_status: String,
    val created_at: String,
    val updated_at: String,
    val conducted_worker_id: String?,
    val conducted_worker_name: String?,
    var is_sync: Boolean,

)