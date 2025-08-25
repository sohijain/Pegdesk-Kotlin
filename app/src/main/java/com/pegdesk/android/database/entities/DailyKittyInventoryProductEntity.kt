package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity
data class DailyKittyInventoryProductEntity(
    @PrimaryKey
    var id: String,
    var name: String?,
    var type: String?,
    var active_status: String,
    var created_at: String,
    var updates_at: String,
)
