package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.pegdesk.android.database.typeconverters.StringListTypeConverter

@Entity
data class CollectionSpecialistDataEntities(
    @PrimaryKey
    val id: String,
    val title: String?,
    val description: String?,
    val audit_type: String?,
    val sort: Int?,
    val active_status: String?,
    val created_at: String?,
    val updated_at: String?,
    val is_sync: Boolean
)

@Entity
data class SelfAuditAllQuestionsEntity(
    @PrimaryKey
    val id: String,
    val auditor_main_table_id: String,
    val type: String?,
    val question: String?,
    @TypeConverters(StringListTypeConverter::class)
    val weight: List<String>?,
    val sort: Int?,
    val active_status: String?,
    val created_at: String?,
    val updated_at: String?
)