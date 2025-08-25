package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity
data class SelfAuditAuditorMainTableEntity (

    @PrimaryKey
    var id: String,
    var title: String,
    var description: String?,
    var audit_type: String,
    var sort: Int?,
    var active_status: String,
    var created_at: String,
    var updated_at: String
)