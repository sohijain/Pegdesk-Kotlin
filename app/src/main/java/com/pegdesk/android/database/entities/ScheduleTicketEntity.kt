package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity
data class ScheduleTicketEntity(


    @PrimaryKey
    val id: String,
    val subject: String?,
    val message: String?,
    val priority: String?,
    val due_on: String?,
    val is_private :Boolean?,
    val is_ticket_recur:Boolean?,
    val title:String,
    val selected_week:String,
    val selected_month:String,
    val select_week:String,
    val start_date:String,
    val end_date :String,
    val is_recur:Boolean,
    val frequency:String,
    val day:String,
    val area_id:String,
    val account_id:String,
    val assigned_to:String,
    val category:String,
    val active_status:String,
    val created_at: String?,
    val updated_at: String,
    val mode:String)
