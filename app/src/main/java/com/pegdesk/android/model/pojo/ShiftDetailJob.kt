package com.pegdesk.android.model.pojo

import com.pegdesk.android.model.response.Account
import com.pegdesk.android.repository.com.pegdesk.android.model.response.HolidayData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.RateData

data class ShiftDetailJob(
    val account: Account,
    val holiday: HolidayData,
    val rate: RateData,
    val customer_pay: String,
    val account_id: String,
    val end_at: String,
    val id: Int,
    val shift_detail_id: String,
    val shift_id: Any,
    val start_at: String,
    val status: String,
    val total_minutes: String
)