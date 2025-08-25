package com.pegdesk.android.model.response

data class CreateTaskModel(
    val frontline_task: FrontlineTask,
    val success: Boolean
) {
    data class FrontlineTask(
        val address_id: Any,
        val area: Area,
        val area_id: String,
        val captured_time: Any,
        val created_at: String,
        val id: String,
        val reason: Any,
        val scanned_at: String,
        val status: String,
        val timeslot: Timeslot,
        val timeslot_id: String,
        val updated_at: String,
        val user: User,
        val user_id: String
    ) {
        data class Area(
            val active_status: String,
            val area_id: String,
            val days: List<Int>,
            val id: String,
            val name: String,
            val qr_code: String,
            val qr_code_urls: QrCodeUrls,
            val schedule_at: String,
            val schedule_at_utc: String,
            val timezone_config_id: Any,
            val turn_off: Boolean
        ) {
            data class QrCodeUrls(
                val medium: String,
                val original: String,
                val small: String
            )
        }

        data class Timeslot(
            val area_id: String,
            val created_at: String,
            val id: String,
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
            val default_account: DefaultAccount,
            val department_id: Any,
            val dob_password: String,
            val email: String,
            val employee_id: String,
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
            val photo_path: Any,
            val photo_urls: PhotoUrls,
            val provider: Any,
            val qr_notifications: Boolean,
            val quote_notifications: Boolean,
            val region_id: Any,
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
            data class DefaultAccount(
                val account_number: String,
                val id: String,
                val name: String
            )

            class PhotoUrls
        }
    }
}