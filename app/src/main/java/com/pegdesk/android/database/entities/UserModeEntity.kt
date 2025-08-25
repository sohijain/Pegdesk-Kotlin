package com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class UserModeEntity(
    @PrimaryKey
    val id: String,

    val mode: String?,

    val role: String? ,

    val last_name: String? ,

    val first_name: String? ,

    val email: String?
)