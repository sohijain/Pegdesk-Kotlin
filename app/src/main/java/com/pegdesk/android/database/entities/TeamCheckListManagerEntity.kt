package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*

@Entity
data class TeamCheckListManagerEntity(
    @PrimaryKey
    val id: String,
    val user_id: String?,
    val manager_id: String,
    val company_id:String,
    val year :String,
    val month:String,
    val active_status:String,
    val created_at: String,
    val updated_at:String,
    var is_sync :Boolean,

    )
