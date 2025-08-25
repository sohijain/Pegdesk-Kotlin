package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class LogBookRestroomEntity(
    @PrimaryKey
    val id:String,
    val user_id: String?,
    val day_date: String,
    val restroom: String,
    val active_status: String,
    val shift_hours: String,
    val created_at:String,
    val updated_at:String,
    var is_sync:Boolean
)

@Entity
data class LogBookRestroomSectionEntity(
    @PrimaryKey
    val id:String,
    val restroom_portering_id: String,
    val in_time: String,
    val out_time: String,
    val restroom_condition: String,
    val next_restroom: String,
    val active_status: String,
    val initial_url: String?,
    val created_at: String,
    val updated_at: String,
    var is_sync: Boolean
)

@Entity
data class LogBookRestroomLineItemEntity(
    @PrimaryKey
    val id:String,
    val restroom_portering_section_id:String,
    val name:String,
    val is_checked:Boolean,
    val sort:Int,
    val active_status:String,
    val created_at:String,
    val updated_at:String,
    val is_sync:Boolean
)

@Entity
data class LogBookRestroomCommentEntity(
    @PrimaryKey
    val id:String,
    val restroom_portering_id:String,
    val comments:String,
    val measure_taken:String,
    val restroom:String,
    val active_status:String,
    val discrepancies:String,
    val created_at:String,
    val updated_at:String,
    val is_sync: Boolean
)

@Entity
data class LogBookRestroomShiftEntity(
    @PrimaryKey
    val id:String,
    val restroom_portering_id:String,
    val supervisor_id:String,
    val employee_signature_url:String?,
    val on_time:String,
    val break_1_time:String,
    val lunch_time:String,
    val sort:Int,
    val break_2_time:String,
    val active_status:String,
    val off_time:String,
    val created_at:String,
    val updated_at:String,
    val is_sync: Boolean
)

