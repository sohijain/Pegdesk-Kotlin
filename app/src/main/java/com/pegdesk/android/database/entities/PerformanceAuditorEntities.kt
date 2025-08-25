package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class PerformanceAuditorEntity(
    @PrimaryKey
    val id: String,
    val user_id: String?,
    val last_step: Int?,
    val active_status: String,
    val created_at: String,
    val updated_at: String,
    val status: String,
    val account_id: String,
    val is_sync: Boolean
)

@Entity
data class PerformanceAuditorSectionEntity(
    @PrimaryKey
    val id: String,
    val auditor_id: String,
    val auditor_main_table_id: String?,
    val sort: Int?,
    val active_status: String,
    val created_at: String,
    val updated_at: String,
)
@Entity
data class PerformanceAuditorSectionLineItemEntity(
    @PrimaryKey
    val id: String,
    val auditor_sections_id: String?,
    val auditor_main_question_id: String?,
    val sort: Int?,
    val is_checked: Boolean?,
    val value: Double?,
    val notes: String?,
    val active_status: String,
    val created_at: String,
    val updated_at: String,
    val auditor_sections_category_id: String?
)
@Entity
data class PerformanceAuditorMainTableEntity(
    @PrimaryKey
    val id: String,
    val title: String?,
    val description: String?,
    val audit_type: String?,
    val sort: Int?,
    val active_status: String,
    val created_at: String,
    val updated_at: String
)
