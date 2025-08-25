package com.pegdesk.android.model.response

data class FrontLineJobsResponse(
    val success: Boolean,
    val user: User
) {
    data class User(
        val account_timezone: String,
        val account_wide: Boolean,
        val accounts: List<Account>,
        val active_status: String,
        val address: Address,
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
        data class Account(
            val account_number: String,
            val active_status: String,
            val address: Address,
            val company_associated: Boolean,
            val company_id: String,
            val contact2_FN: Any,
            val contact2_LN: Any,
            val contact2_email: Any,
            val contact2_phone: Any,
            val created_at: String,
            val email: Any,
            val first_name: String,
            val generic_url: String,
            val holidays: List<Holiday>,
            val id: String,
            val inspection_forms: List<InspectionForm>,
            val last_name: String,
            val last_ref: Int,
            val mode: String,
            val name: String,
            val owner_user_id: String,
            val phone_number: Any,
            val photo_path: String,
            val photo_urls: PhotoUrls,
            val region: Region,
            val region_id: String,
            val timezone: String,
            val timezone_config_id: Any,
            val token: String,
            val updated_at: String,
            val user_id: String
        ) {
            data class Address(
                val address: Any,
                val city: String,
                val country: String,
                val created_at: String,
                val formatted_address: String,
                val id: String,
                val latitude: Double,
                val longitude: Double,
                val state: String,
                val timezone: String,
                val updated_at: String,
                val zip: String
            )

            data class Holiday(
                val active_status: String,
                val created_at: String,
                val holiday_date: String,
                val holiday_reason: String,
                val id: String,
                val is_recurring: Boolean,
                val updated_at: String
            )

            data class InspectionForm(
                val active_status: String,
                val created_at: String,
                val criteria: Any,
                val department_id: Any,
                val form_category: String,
                val hidden_status: Boolean,
                val hidden_value: Boolean,
                val id: String,
                val inventory: Boolean,
                val mode: String,
                val name: String,
                val `private`: Boolean,
                val updated_at: String
            )

            data class PhotoUrls(
                val medium: String,
                val original: String,
                val small: String
            )

            data class Region(
                val active_status: String,
                val created_at: String,
                val id: String,
                val name: String,
                val updated_at: String
            )
        }

        data class Address(
            val address: Any,
            val city: String,
            val country: String,
            val created_at: String,
            val formatted_address: String,
            val id: String,
            val latitude: Int,
            val longitude: Int,
            val state: String,
            val timezone: Any,
            val updated_at: String,
            val zip: String
        )

        data class DefaultAccount(
            val account_number: String,
            val id: String,
            val name: String
        )

        class PhotoUrls
    }
}