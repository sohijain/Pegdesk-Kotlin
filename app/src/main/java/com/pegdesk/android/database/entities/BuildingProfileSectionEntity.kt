package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class BuildingProfileSectionEntity(
    @PrimaryKey
    val id: String,
    val building_profile_id: String,
    val area_name: String,
    val total: Int?,
    val comments: String?,
    val sort: Int,
    val active_status: String,
    val created_at: String,
    val updated_at: String,
)
