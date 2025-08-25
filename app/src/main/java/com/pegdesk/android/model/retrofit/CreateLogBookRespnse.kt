package com.pegdesk.android.model.retrofit

import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.response.LogBookDetailResponse

data class CreateLogBookRespnse(
    val logbookLog: LogbookLog,
) :BaseResponse(){
    data class LogbookLog(
        val active_status: String,
        val comment: String,
        val created_at: String,
        val id: Int,
        val initial: String,
        val is_agreed: Boolean,
        val logbook: Logbook,
        val logbook_id: String,
        val logbook_time_slots: LogbookTimeSlots,
        val logbook_timeslot_id: String,
        val name: String,
        val reviewed_at: String,
        val start_time_utc: String,
        val status: String,
        val updated_at: String,
        val user: User,
        val user_id: String
    ) {
        data class Logbook(
            val account_id: String,
            val active_status: String,
            val area_type_id: String,
            val created_at: String,
            val days: List<Int>,
            val floor_id: String,
            val id: Int,
            val log_number: String,
            val name: String,
            val qr_code: String,
            val qr_code_urls: QrCodeUrls,
            val schedule_at: String,
            val turnoff: Boolean,
            val updated_at: String
        ) {
            data class QrCodeUrls(
                val medium: String,
                val original: String,
                val small: String
            )
        }

        data class LogbookTimeSlots(
            val active_status: String,
            val created_at: String,
            val id: Int,
            val logbook_id: String,
            val start_time: String,
            val start_time_utc: String,
            val updated_at: String
        )

        data class User(
            val account_timezone: String,
            val account_wide: Boolean,
            val active_status: String,
            val all_inspection_email: Boolean,
            val all_ticket_activity: Boolean,
            val chi_survey_notifications: Boolean,
            val contains_deficiency: Boolean,
            val created_at: String,
            val daily: Boolean,
            val daily_hours: Int,
            val daily_hours_unit: String,
            val department_id: Any,
            val dob_password: String,
            val email: String,
            val employee_id: Any,
            val enable_preferences: Boolean,
            val escalation: Boolean,
            val escalation_hours: Int,
            val escalation_hours_unit: String,
            val first_name: String,
            val has_comments: Boolean,
            val has_photos: Boolean,
            val id: String,
            val inspection_notifications: Boolean,
            val last_name: String,
            val mode: String,
            val monthly: Boolean,
            val no_deficiency: Boolean,
            val no_inspection_email: Boolean,
            val no_of_rows: Int,
            val pegassure_activity: Boolean,
            val photo_path: String,
            val photo_urls: PhotoUrls,
            val provider: Any,
            val qr_notifications: Boolean,
            val quote_notifications: Boolean,
            val region_id: String,
            val role: String,
            val roleCheck: Int,
            val selected_mode: String,
            val sign_in_count: Int,
            val social_photo_url: Any,
            val ticket_notifications: Boolean,
            val timezone: String,
            val timezone_config_id: Any,
            val updated_at: String,
            val username: String,
            val weekly: Boolean
        ) {
            data class PhotoUrls(
                val medium: String,
                val original: String,
                val small: String
            )
        }
    }
}