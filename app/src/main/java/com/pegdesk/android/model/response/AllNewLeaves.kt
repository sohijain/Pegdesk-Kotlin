package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.AttachmentsAttributesItem

data class AllNewLeaves(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("type")
    var type: String? = null,
    @SerializedName("day_coverage")
    var day_coverage: String? = null,
    @SerializedName("start_date")
    var start_date: String? = null,
    @SerializedName("end_date")
    var end_date: String? = null,
    @SerializedName("status")
    var status: String? = null,
    @SerializedName("time_duration")
    var time_duration: String? = null,
    @SerializedName("manager_id")
    var manager_id: String? = null,
    @SerializedName("user_id")
    var user_id: String? = null,
    @SerializedName("department_id")
    var department_id: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null,
    @SerializedName("created_at")
    var created_at: String? = null,
    @SerializedName("updated_at")
    var updated_at: String? = null,
    @SerializedName("info")
    var info: String? = null,
    @SerializedName("reject_reason")
    var reject_reason: String? = null,
    @SerializedName("manager")
    var manager: Managersss? = null,
    @SerializedName("user")
    var user: Usersss? = null,
    @SerializedName("department")
    var department: Departmentsss? = null,
    @SerializedName("start_time") var startTime:String ?=null,
    @SerializedName("end_time") var endTime:String ?=null,
    @SerializedName("account_id") var accountId :String?=null,
    @SerializedName("account") var account: Accounts?=null,
    @SerializedName("attachments")
    var attachments: ArrayList<AttachmentsAttributesItem>


):BaseResponse()

data class Managersss(
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("first_name")
    var first_name: String? = null,
    @SerializedName("last_name")
    var last_name: String? = null,
    @SerializedName("email")
    var email: String? = null
){
    fun getFullName():String{
        return first_name +""+last_name
    }
}

data class Usersss(
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("first_name")
    var first_name: String? = null,
    @SerializedName("last_name")
    var last_name: String? = null,
    @SerializedName("email")
    var email: String? = null
)

data class Departmentsss(
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("name")
    var name: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null
)
