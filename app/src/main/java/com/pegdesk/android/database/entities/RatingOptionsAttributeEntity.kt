package com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class RatingOptionsAttributeEntity(

    @PrimaryKey
    val id: String,

    val rating_type_id: String,

    val is_default: Boolean?,

    val active_status: String?,

    val updated_at: String?,

    val choice_name: String?,

    val name: String?,

    val created_at: String?,

    val choice: String?,

    val value: Int?,

    val color_code: String?,

    val deficient: Boolean?
)
