package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.PerformanceAuditDataWithQuestions

@Entity
data class PerformanceAuditDataEntity(
    @PrimaryKey
    val id: String,
    val title: String?,
    val description: String?,
    val audit_type: String?,
    val sort: Int?,
    val account_id: String?,
    val active_status: String,
    val created_at: String,
    val updated_at: String,
)

@Entity
data class PerformanceAuditQuestionEntity(
    @PrimaryKey
    val id: String,
    val auditor_main_table_id: String,
    val type: String?,
    val question: String?,
    val weight: String?,
    val sort: Int?,
    val active_status: String,
    val created_at: String,
    val updated_at: String
)