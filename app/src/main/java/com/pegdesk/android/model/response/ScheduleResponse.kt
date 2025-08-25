package com.pegdesk.android.model.response

data class ScheduleResponse(
    val future_schedules: List<FutureSchedule>,
    val pending_schedules: List<PendingSchedule>,
    val success: Boolean
) {
    data class FutureSchedule(
        val area: Area,
        val area_id: String,
        val created_at: String,
        val id: String,
        val start_time: String,
        val start_time_utc: String,
        val start_time_zone: String,
        val timezone: String,
        val updated_at: String
    ) {
        data class Area(
            val account: Account,
            val active_status: String,
            val area_id: String,
            val area_type: AreaType,
            val days: List<Int>,
            val floor: Floor,
            val id: String,
            val name: String,
            val qr_code: String,
            val qr_code_urls: QrCodeUrls,
            val schedule_at: String,
            val schedule_at_utc: String,
            val timezone_config_id: Any,
            val turn_off: Boolean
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
                val quotas: List<Quota>,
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

                data class Quota(
                    val account_id: String,
                    val created_at: String,
                    val id: String,
                    val quota_amount: Int,
                    val quota_year: String,
                    val updated_at: String
                )

                data class Region(
                    val active_status: String,
                    val created_at: String,
                    val id: String,
                    val name: String,
                    val updated_at: String
                )
            }

            data class AreaType(
                val active_status: String,
                val id: String,
                val name: String
            )

            data class Floor(
                val id: String,
                val name: String
            )

            data class QrCodeUrls(
                val medium: String,
                val original: String,
                val small: String
            )
        }
    }

    data class PendingSchedule(
        val area: Area,
        val area_id: String,
        val created_at: String,
        val id: String,
        val start_time: String,
        val start_time_utc: String,
        val start_time_zone: String,
        val timezone: String,
        val updated_at: String
    ) {
        data class Area(
            val account: Account,
            val active_status: String,
            val area_id: String,
            val area_type: AreaType,
            val days: List<Int>,
            val floor: Floor,
            val id: String,
            val name: String,
            val qr_code: String,
            val qr_code_urls: QrCodeUrls,
            val schedule_at: String,
            val schedule_at_utc: String,
            val timezone_config_id: Any,
            val turn_off: Boolean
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
                val quotas: List<Quota>,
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

                data class Quota(
                    val account_id: String,
                    val created_at: String,
                    val id: String,
                    val quota_amount: Int,
                    val quota_year: String,
                    val updated_at: String
                )

                data class Region(
                    val active_status: String,
                    val created_at: String,
                    val id: String,
                    val name: String,
                    val updated_at: String
                )
            }

            data class AreaType(
                val active_status: String,
                val id: String,
                val name: String
            )

            data class Floor(
                val id: String,
                val name: String
            )

            data class QrCodeUrls(
                val medium: String,
                val original: String,
                val small: String
            )
        }
    }
}