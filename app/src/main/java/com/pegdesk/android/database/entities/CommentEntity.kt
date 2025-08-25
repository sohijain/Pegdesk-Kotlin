package com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class CommentEntity(
    @PrimaryKey
    var id: String,

    val user_id: String?,

    var ticket_id: String?,

    val description: String?,

    val created_at: String?,

    val updated_at: String?,

    val active_status: String?,

    var is_sync:Boolean,

)


