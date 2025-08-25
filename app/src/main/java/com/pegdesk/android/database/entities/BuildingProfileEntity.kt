package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class BuildingProfileEntity(
    @PrimaryKey
    val id: String,
    val user_id: String?,
    val building_name: String,
    val address: String,
    val city: String,
    val state: String,
    val zip: String,
    val active_status: String,
    val created_at: String,
    val updated_at: String,
    val account_id: String,
    var is_sync: Boolean,

)