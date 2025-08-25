package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity
data class DailyKittyEntity(
    @PrimaryKey
    val id:String,
    val user_id: String?,
    val location:String?,
    val shift_time:String?,
    val comments:String?,
    val account_id:String?,
    val date :String?,
    val active_status :String,
    val created_at :String,
    val updated_at :String,
    val is_sync: Boolean
)
