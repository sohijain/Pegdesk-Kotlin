package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class SelfAuditAuditorSectionsListEntity (

    @PrimaryKey
    var id: String,
    var auditor_id: String,
    var auditor_main_table_id: String,
    var sort: Int?,
    var active_status: String,
    var created_at: String,
    var updated_at: String
)