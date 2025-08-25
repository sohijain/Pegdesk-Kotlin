package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName

data class QRUser(

	@field:SerializedName("selected_mode")
	val selectedMode: String? = null,

	@field:SerializedName("sign_in_count")
	val signInCount: Int? = null,

	@field:SerializedName("default_account")
	val defaultAccount: List<AccountsInfoItem>? = null,

	@field:SerializedName("no_inspection_email")
	val noInspectionEmail: Boolean? = null,

	@field:SerializedName("mode")
	val mode: String? = null,

	@field:SerializedName("id")
	val id: String? = null,

	@field:SerializedName("timezone_config_id")
	val timezoneConfigId: Any? = null,

	@field:SerializedName("has_photos")
	val hasPhotos: Boolean? = null,

	@field:SerializedName("social_photo_url")
	val socialPhotoUrl: Any? = null,

	@field:SerializedName("all_ticket_activity")
	val allTicketActivity: Boolean? = null,

	@field:SerializedName("enable_preferences")
	val enablePreferences: Boolean? = null,

	@field:SerializedName("region_id")
	val regionId: Any? = null,

	@field:SerializedName("account_wide")
	val accountWide: Boolean? = null,

	@field:SerializedName("photo_path")
	val photoPath: Any? = null,

	@field:SerializedName("quote_notifications")
	val quoteNotifications: Boolean? = null,

	@field:SerializedName("escalation_hours_unit")
	val escalationHoursUnit: String? = null,

	@field:SerializedName("has_comments")
	val hasComments: Boolean? = null,

	@field:SerializedName("daily")
	val daily: Boolean? = null,

	@field:SerializedName("employee_id")
	val employeeId: String? = null,

	@field:SerializedName("monthly")
	val monthly: Boolean? = null,

	@field:SerializedName("dob_password")
	val dobPassword: String? = null,

	@field:SerializedName("role")
	val role: String? = null,

	@field:SerializedName("roleCheck")
	val roleCheck: Int? = null,

	@field:SerializedName("timezone")
	val timezone: String? = null,

	@field:SerializedName("all_inspection_email")
	val allInspectionEmail: Boolean? = null,

	@field:SerializedName("daily_hours_unit")
	val dailyHoursUnit: String? = null,

	@field:SerializedName("created_at")
	val createdAt: String? = null,

	@field:SerializedName("ticket_notifications")
	val ticketNotifications: Boolean? = null,

	@field:SerializedName("weekly")
	val weekly: Boolean? = null,

	@field:SerializedName("updated_at")
	val updatedAt: String? = null,

	@field:SerializedName("provider")
	val provider: Any? = null,

	@field:SerializedName("first_name")
	val firstName: String? = null,

	@field:SerializedName("email")
	val email: String? = null,

	@field:SerializedName("account_timezone")
	val accountTimezone: String? = null,

	@field:SerializedName("no_of_rows")
	val noOfRows: Int? = null,

	@field:SerializedName("contains_deficiency")
	val containsDeficiency: Boolean? = null,

	@field:SerializedName("address")
	val address: AddressLocation? = null,

	@field:SerializedName("department_id")
	val departmentId: Any? = null,

	@field:SerializedName("chi_survey_notifications")
	val chiSurveyNotifications: Boolean? = null,

	@field:SerializedName("last_name")
	val lastName: String? = null,

	@field:SerializedName("no_deficiency")
	val noDeficiency: Boolean? = null,

	@field:SerializedName("photo_urls")
	val photoUrls: PhotoUrls? = null,

	@field:SerializedName("escalation_hours")
	val escalationHours: Int? = null,

	@field:SerializedName("active_status")
	val activeStatus: String? = null,

	@field:SerializedName("escalation")
	val escalation: Boolean? = null,

	@field:SerializedName("qr_notifications")
	val qrNotifications: Boolean? = null,

	@field:SerializedName("accounts")
	val accounts: List<AccountsInfoItem>? = null,

	@field:SerializedName("inspection_notifications")
	val inspectionNotifications: Boolean? = null,

	@field:SerializedName("daily_hours")
	val dailyHours: Int? = null,

	@field:SerializedName("username")
	val username: String? = null
)