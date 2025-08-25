package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class AuditorSectionsLineItemsEntity (

    @PrimaryKey
    var id: String,
    var auditor_id: String?,
    var auditor_sections_id: String,
    var auditor_main_question_id: String,
    var auditor_sections_category_id: String?,
    var sort: Int?,
    var is_checked: Boolean?,
    var value: Float?,
    var notes: String?,
    var active_status: String,
    var created_at: String,
    var updated_at: String
)