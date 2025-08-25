package com.pegdesk.android.model.retrofit

import com.pegdesk.android.model.BaseResponse

data class ScheduleTicketResponse(
    val count: String,
    val no_of_rows: String,
    val pages: Int,
    val scheduleTickets: List<ScheduleTicket>,
):BaseResponse() {
    data class ScheduleTicket(
        val account: Account,
        val account_id: String,
        val active_status: String,
        val area_id: String,
        val assigned_to: String,
        val attachments: List<Attachment>,
        val category: String,
        val created_at: String,
        val created_by: String,
        val day: Any,
        val due_on: String,
        val end_date: Any,
        val frequency: Any,
        val id: Int,
        val is_private: Boolean,
        val is_recur: Boolean,
        val is_ticket_recur: Boolean,
        val message: String,
        val priority: String,
        val reminders: List<Reminder>,
        val select_week: Any,
        val selected_month: Any,
        val selected_week: Any,
        val start_date: String,
        val subject: String,
        val ticket_events: List<TicketEvent>,
        val title: String,
        val updated_at: String
    ) {
        data class Account(
            val company_associated: Boolean,
            val generic_url: String,
            val id: String,
            val name: String,
            val photo_urls: PhotoUrls,
            val timezone: String
        ) {
            class PhotoUrls
        }

        data class Attachment(
            val id: String,
            val photo_urls: PhotoUrls
        ) {
            data class PhotoUrls(
                val medium: String,
                val original: String,
                val small: String
            )
        }

        data class Reminder(
            val id: Int,
            val note: String,
            val sort: Int,
            val start_at: String
        )

        data class TicketEvent(
            val account_id: String,
            val active_status: String,
            val created_at: String,
            val id: Int,
            val schedule_ticket_id: String,
            val start_time: String,
            val updated_at: String
        )
    }
}