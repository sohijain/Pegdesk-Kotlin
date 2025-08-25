package com.pegdesk.android.model.retrofit

import com.pegdesk.android.model.retrofit.inner.AttachmentsAttributesItem
import com.pegdesk.android.repository.com.pegdesk.android.model.response.Accounts

data class FrontLineLeaveUpdateData(
    val active_status: String,
    val created_at: String,
    val day_coverage: String,
    val department: Department,
    val department_id: String,
    val end_date: String,
    val end_time: String,
    val id: Int,
    val info: String,
    val manager: Manager,
    val manager_id: String,
    val reject_reason: Any,
    val start_date: String,
    val start_time: String,
    val status: String,
    val time_duration: Int,
    val type: String,
    val updated_at: String,
    val user: User,
    val user_id: String,
   var startTime:String ?=null,
     var endTime:String ?=null,
     var accountId :String?=null,
 var account: Accounts?=null,
    var attachments: ArrayList<AttachmentsAttributesItem>
)