package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class AuditQuestionEntity(
    @PrimaryKey
    val id:Int?,
    val auditor_main_table_id: String?,
    val type: String?,
    val question: String?,
    var is_checked: Boolean?,
    var is_editable: Boolean?,
    var notes: String?,
    val weight: String?,
    val sort: Int?,
    val active_status: String?,
    val created_at: String?,
    val updated_at: String?
)
