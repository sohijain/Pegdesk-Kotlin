package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class SelfAuditListEntity (

    @PrimaryKey
    var id: String,
    var user_id: String?,
    var last_step: String?,
    var info: String?,
    var location: String?,
    var account_id: String?,
    var active_status: String,
    var created_at: String,
    var updated_at: String,
    var customer_id: String?,
    var is_sync: Boolean,
        )