package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.PhotoUrls

data class TimeCardCorrectionsLists(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("type")
    var type: String? = null,
    @SerializedName("date_error")
    var date_error: String? = null,
    @SerializedName("status")
    var status: String? = null,
    @SerializedName("clockout_agreement")
    var clockout_agreement: String? = null,
    @SerializedName("employee_signature")
    var employee_signature: String? = null,
    @SerializedName("manager_signature")
    var manager_signature: String? = null,
    @SerializedName("payroll_signaturepayroll_signature")
    var payroll_signature: String? = null,
    @SerializedName("employee_signed_date")
    var employee_signed_date: String? = null,
    @SerializedName("manager_singed_date")
    var manager_singed_date: String? = null,
    @SerializedName("payroll_signed_date")
    var payroll_signed_date: String? = null,
    @SerializedName("user_id")
    var user_id: String? = null,
    @SerializedName("manager_id")
    var manager_id: String? = null,
    @SerializedName("payroll_id")
    var payroll_id: String? = null,
    @SerializedName("shift_detail_id")
    var shift_detail_id: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null,
    @SerializedName("created_at")
    var created_at: String? = null,
    @SerializedName("updated_at")
    var updated_at: String? = null,
    @SerializedName("corrections")
    var corrections: List<CorrectionsData>,
    @SerializedName("manager")
    var manager: CorrectionsManagerData,
    @SerializedName("employee")
    var employee: CorrectionsEmployeeData,
    @SerializedName("payroll")
    var payroll: CorrectionsPayrollData,
    @SerializedName("shiftDetail")
    var shiftDetail: CorrectionsShiftData,
    @SerializedName("employee_signature_urls")
    var employee_signature_urls: PhotoUrls,
    @SerializedName("manager_signature_urls")
    var manager_signature_urls: PhotoUrls,
    @SerializedName("payroll_signature_urls")
    var payroll_signature_urls: PhotoUrls

)