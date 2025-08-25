package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.Address
import com.pegdesk.android.model.response.PhotoUrls

data class PayrollFrontlineUserLists(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("first_name")
    var first_name: String? = null,
    @SerializedName("last_name")
    var last_name: String? = null,
    @SerializedName("role")
    var role: String? = null,
    @SerializedName("photo_path")
    var photo_path: String? = null,
    @SerializedName("email")
    var email: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null,
    @SerializedName("timezone")
    var timezone: String? = null,
    @SerializedName("created_at")
    var created_at: String? = null,
    @SerializedName("updated_at")
    var updated_at: String? = null,
    @SerializedName("provider")
    var provider: String? = null,
    @SerializedName("social_photo_url")
    var social_photo_url: String? = null,
    @SerializedName("region_id")
    var region_id: String? = null,
    @SerializedName("no_of_rows")
    var no_of_rows: String? = null,
    @SerializedName("quote_notifications")
    var quote_notifications: String? = null,
    @SerializedName("ticket_notifications")
    var ticket_notifications: String? = null,
    @SerializedName("inspection_notifications")
    var inspection_notifications: String? = null,
    @SerializedName("phone_number")
    var phone_number: String? = null,
    @SerializedName("daily")
    var daily: String? = null,
    @SerializedName("weekly")
    var weekly: String? = null,
    @SerializedName("monthly")
    var monthly: String? = null,
    @SerializedName("all_inspection_email")
    var all_inspection_email: String? = null,
    @SerializedName("no_deficiency")
    var no_deficiency: String? = null,
    @SerializedName("contains_deficiency")
    var contains_deficiency: String? = null,
    @SerializedName("has_photos")
    var has_photos: String? = null,
    @SerializedName("has_comments")
    var has_comments: String? = null,
    @SerializedName("no_inspection_email")
    var no_inspection_email: String? = null,
    @SerializedName("all_ticket_activity")
    var all_ticket_activity: String? = null,
    @SerializedName("escalation")
    var escalation: String? = null,
    @SerializedName("daily_hours")
    var daily_hours: String? = null,
    @SerializedName("escalation_hours")
    var escalation_hours: String? = null,
    @SerializedName("daily_hours_unit")
    var daily_hours_unit: String? = null,
    @SerializedName("escalation_hours_unit")
    var escalation_hours_unit: String? = null,
    @SerializedName("sign_in_count")
    var sign_in_count: String? = null,
    @SerializedName("username")
    var username: String? = null,
    @SerializedName("employee_id")
    var employee_id: String? = null,
    @SerializedName("qr_notifications")
    var qr_notifications: String? = null,
    @SerializedName("dob_password")
    var dob_password: String? = null,
    @SerializedName("enable_preferences")
    var enable_preferences: String? = null,
    @SerializedName("chi_survey_notifications")
    var chi_survey_notifications: String? = null,
    @SerializedName("timezone_config_id")
    var timezone_config_id: String? = null,
    @SerializedName("mode")
    var mode: String? = null,
    @SerializedName("selected_mode")
    var selected_mode: String? = null,
    @SerializedName("account_wide")
    var account_wide: String? = null,
    @SerializedName("department_id")
    var department_id: String? = null,
    @SerializedName("pegassure_activity")
    var pegassure_activity: String? = null,
    @SerializedName("scan_type")
    var scan_type: String? = null,
    @SerializedName("sms_send")
    var sms_send: String? = null,
    @SerializedName("inventory_access")
    var inventory_access: String? = null,
    @SerializedName("phone_clock_in")
    var phone_clock_in: String? = null,
    @SerializedName("overtime")
    var overtime: String? = null,
    @SerializedName("pin_number")
    var pin_number: String? = null,
    @SerializedName("membership_type")
    var membership_type: String? = null,
    @SerializedName("exemption_type")
    var exemption_type: String? = null,
    @SerializedName("emergency_contact_number")
    var emergency_contact_number: String? = null,
    @SerializedName("primary_email")
    var primary_email: String? = null,
    @SerializedName("secondary_email")
    var secondary_email: String? = null,
    @SerializedName("face_descriptor")
    var face_descriptor: ArrayList<String>? = null,
    @SerializedName("account_timezone")
    var account_timezone: String? = null,
    @SerializedName("default_account")
    var default_account: DefaultAccounts,
    @SerializedName("address")
    var address: Address,
    @SerializedName("accounts")
    var accounts: ArrayList<AccountsDetailsData>,
    @SerializedName("photo_urls")
    var photo_urls: PhotoUrls

)