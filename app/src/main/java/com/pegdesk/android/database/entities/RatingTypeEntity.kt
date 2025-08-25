package com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class RatingTypeEntity(
    @PrimaryKey
    val id: String,
    val name: String?,
    val prefix: String?,
    val suffix: String?,
    val choice: String?,
    val inspectorChoice: Int?,
    val category: String?,
    val created_at: String?,
    val updated_at: String?,
    val active_status: String?,
    )
/*
   @field:SerializedName("rating_options_attributes")
    val ratingOptionsAttributes: List<RatingOptionAttributeItem
 */