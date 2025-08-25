package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class RequestFormEntity(
    @PrimaryKey
    val id:String,
    val user_id: String?,
    val date: String,
    val completed: Boolean,
    val request: String,
    val requester: String,
    val given_to_id: String,
    val notes: String?,
    val active_status:String,
    val created_at:String,
    val updated_at:String,
    var is_sync:Boolean
)

@Entity
data class RequestFormSectionEntity(
    @PrimaryKey
    val id:String,
    val request_form_id: String,
    val checked_count: Int,
    val total_count: Int,
    val active_status: String,
    val created_at: String,
    val updated_at: String,
    var is_sync: Boolean
)

@Entity
data class RequestFormLineItemEntity(
    @PrimaryKey
    val id:String,
    val request_form_sections_id:String,
    val name:String,
    val checked:Boolean,
    val sort:Int,
    val active_status:String,
    val created_at:String,
    val updated_at:String,
    val is_sync:Boolean
)
