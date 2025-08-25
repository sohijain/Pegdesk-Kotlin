package com.pegdesk.android.model.response

data class InspectionScheduleResponse(
    val count: String,
    val events: List<Event>,
    val success: Boolean
) {
    data class Event(
        val account: Account,
        val account_id: String,
        val created_at: String,
        val end_time: String,
        val id: Int,
        val schedule: Schedule,
        val schedule_id: String,
        val start_time: String,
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

        data class Schedule(
            val account_id: String,
            val active_status: String,
            val created_at: String,
            val day: String,
            val end_date: String,
            val frequency: String,
            val id: Int,
            val inspection_form_id: String,
            val recur: Boolean,
            val select_week: Int,
            val selected_month: Int,
            val selected_week: Int,
            val start_date: String,
            val title: String,
            val updated_at: String,
            val user_id: Int
        )
    }
}