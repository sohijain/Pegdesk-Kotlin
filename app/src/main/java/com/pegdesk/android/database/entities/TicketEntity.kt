package com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.retrofit.inner.*
import java.util.ArrayList

@Entity
data class TicketEntity(
    @PrimaryKey
    val id: String,

    val user_id: String?,

    val account_id: String?,

    val raised_by_id: String?,

    val inspection_id: String?,

    val line_item_id: String?,

    val category_id: String?,

    val section_id: String?,

    val chi_survey_response_id: String?,

    val timezone_config_id: String?,

    val region_id: String?,

    val is_private: Boolean,

    val subject: String?,

    val created_at: String?,

    val due_on: String?,

    val mode: String?,

    val updated_at: String?,

    val ticket_created_for_inspection: Boolean,

    val elapsed_days: String?,

    val chi_ticket: Boolean,

    val private_ticket: Boolean,

    val end_time: String?,

    val emails_sent_to_count: Int?,

    val is_deficient: Boolean,

    val message: String?,
    val priority: String?,
    val start_time: String?,

    val active_status: String?,

    val status: String?,

    val is_sync: Boolean,

    val ticket_event_id :String


)