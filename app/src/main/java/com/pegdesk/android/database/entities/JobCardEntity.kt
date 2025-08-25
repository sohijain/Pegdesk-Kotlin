package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class JobCardEntity(
    @PrimaryKey
    val id: String,
    val user_id: String?,
    val type: String,
    val version_date: String,
    val by: String,
    val account_id: String,
    val location: String,
    val team: String,
    val shift_hours: String,
    val start_time: String?,
    val finish_time: String?,
    val active_status: String,
    val created_at: String,
    val updated_at: String,
    val isSync: Boolean

)
