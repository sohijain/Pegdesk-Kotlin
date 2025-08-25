package com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class LineAttributeEntity (
    @PrimaryKey
    val id: String ,

    val inspection_form_id: String?,

    val section_id: String? ,

    val name: String? ,

    val description: String? ,

    val comment: String? ,

    val weight: Int? ,

    val score: String?,

    val media_url: String? ,

    val rating_option_id: String? ,

    val rating_option_name: String?,

    val rating_type_id: String?,

    val customer_rep_available: Boolean? ,

    val n_a: Boolean? ,

    val ticket_created_for_inspection: Boolean?,

    val quote_created_for_inspection: Boolean?,

    val sort: Int? ,

    val created_at: String? ,

    val updated_at: String? ,

    val active_status: String?

    )
