package com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class CategoryEntity (
    @PrimaryKey
    val id: String,

    val active_status: String?,

    val updated_at: String?,

    val name: String?,

    val created_at: String?
    )