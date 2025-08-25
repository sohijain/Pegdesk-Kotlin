package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class BuildingProfileSectionLineItemEntity(
    @PrimaryKey
    val id: String,
    val building_profile_sections_id: String,
    val column_name: String,
    val column_value: Int?,
    val sort: Int,
    val active_status: String,
    val created_at: String,
    val updated_at: String,
)
