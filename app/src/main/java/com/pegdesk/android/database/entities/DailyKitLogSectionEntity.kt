package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class DailyKitLogSectionEntity(
    @PrimaryKey
    val id:String,
    val daily_kit_log_id:String,
    val specialist :String?,
    val item_id :String?,
    val count :String?,
    val active_status :String,
    val created_at :String,
    val updated_at :String

)
