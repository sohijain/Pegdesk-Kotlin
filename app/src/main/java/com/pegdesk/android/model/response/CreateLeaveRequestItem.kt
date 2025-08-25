package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.response.*
import com.pegdesk.android.model.retrofit.inner.AttachmentsAttributesItem

data class CreateLeaveRequestItem(
    @SerializedName("data"    ) var data    : CreateLeaveRequestItemData?    = CreateLeaveRequestItemData()
):BaseResponse()

data class CreateLeaveRequestItemData(
    @SerializedName("id"            ) var id           : Int?                   = null,
    @SerializedName("type"          ) var type         : String?                = null,
    @SerializedName("day_coverage"  ) var dayCoverage  : String?                = null,
    @SerializedName("start_date"    ) var startDate    : String?                = null,
    @SerializedName("end_date"      ) var endDate      : String?                = null,
    @SerializedName("status"        ) var status       : String?                = null,
    @SerializedName("time_duration" ) var timeDuration : String?                = null,
    @SerializedName("manager_id"    ) var managerId    : String?                = null,
    @SerializedName("user_id"       ) var userId       : String?                = null,
    @SerializedName("department_id" ) var departmentId : String?                = null,
    @SerializedName("active_status" ) var activeStatus : String?                = null,
    @SerializedName("created_at"    ) var createdAt    : String?                = null,
    @SerializedName("updated_at"    ) var updatedAt    : String?                = null,
    @SerializedName("attachments"   ) var attachments  : ArrayList<AttachmentsAttributesItem> = arrayListOf(),
    @SerializedName("manager") var manager:ManagerDetailsResposne?=null,
    @SerializedName("account") var accounts: Account?=Account(),
    @SerializedName("user") var users: com.pegdesk.android.model.retrofit.User?=null,
    @SerializedName("department"    ) var department   : DepartmentData? = DepartmentData(),
    @SerializedName("start_time"    ) var startTime    : String?                = null,
    @SerializedName("end_time"      ) var endTime      : String?                = null,
    @SerializedName("account_id"    ) var accountId    : String?                = null,
    @SerializedName("info"          ) var info         : String?                = null,


):BaseResponse()



