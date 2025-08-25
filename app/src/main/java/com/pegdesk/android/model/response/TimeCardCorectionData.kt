package com.pegdesk.android.model.response

import com.pegdesk.android.model.pojo.ShiftDetailJob

data class TimeCardCorrectionData(
    val active_status: String,
    val clockout_agreement: Boolean,
    val corrections: List<Correction>,
    val created_at: String,
    val date_error: String,
    val employee: Employee,
    val employee_signature: String,
    val employee_signature_urls: EmployeeSignatureUrls,
    val employee_signed_date: String,
    val id: Int,
    val manager: ManagerX,
    val manager_id: String,
    val manager_signature: String,
    val manager_signature_urls: ManagerSignatureUrls,
    val manager_singed_date: String,
    val payroll: Payroll,
    val payroll_id: String,
    val payroll_signature: String,
    val payroll_signature_urls: PayrollSignatureUrls,
    val shiftDetailJobs: ShiftDetailJob,
    val payroll_signed_date: String,
    val shiftDetail: ShiftDetail,
    val shift_detail_id: String,
    val status: String,
    val type: String,
    val updated_at: String,
    val user_id: String
)