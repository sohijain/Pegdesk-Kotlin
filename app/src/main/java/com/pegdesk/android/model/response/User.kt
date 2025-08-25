package com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.FormAccessActions
import com.pegdesk.android.model.retrofit.inner.PhotoUrls

data class User(
    val access_token: String?=null,
    val account_timezone: String?=null,
    val account_wide: Boolean?=null,
    val active_status: String?=null,
    val chi_survey_notifications: Boolean?=null,
    val created_at: String?=null,
    val dob_password: String?=null,
    val email: String?=null,
    val employee_id: Any?=null,
    val enable_preferences: Boolean?=null,
    val first_name: String?=null,
    val id: String?=null,
    val inspection_notifications: Boolean?=null,
    val inspections: Inspections,
    val last_name: String?=null,
    val mode: String?=null,
    val no_of_rows: Int?=null,
    val photo_path: String?=null,
    val photo_urls: PhotoUrls?=null,
    val position: Position,
    val provider: Any?=null,
    val qr_notifications: Boolean?=null,
    val quote_notifications: Boolean?=null,
    val refresh_token: String?=null,
    val exemption_type: String?=null,
    val employeeId: String?=null,
    val payroll_access: String?=null,
    //val region: Region,
    val region_id: String?=null,
    val role: String?=null,
    val roleCheck: Int?=null,
    val selected_mode: String?=null,
    val sign_in_count: Int?=null,
    val social_photo_url: Any?=null,
    val summaries: Summaries,
    val ticket_notifications: Boolean?=null,
    val tickets: Tickets,
    val timezone: String?=null,
    val timezone_config_id: Any?=null,
    val updated_at: String?=null,
    val username: String?=null,
    val scan_type: String?=null,
    val quality_review: Boolean?=null,
    val form_access_actions: FormAccessActions,
    @field:SerializedName("inventory_access")
    var inventoryAccess : ArrayList<String> = arrayListOf(),
    val safety_access: Boolean?=null,

    ):BaseResponse()