package com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class SectionAttributeEntity(
    @PrimaryKey
    var id: String,

    val inspection_form_id: String?,

    val n_a: Boolean?,

    val active_status: String?,

    val updated_at: String?,

    val name: String?,

    /*"line_items_attributes")
     val lineItemsAttributes: List<LineItemsAttributesItem?>? ,*/
    val created_at: String?,

    val sort: Int?
)