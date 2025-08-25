package com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class AllLeaveData(
    @SerializedName("success")
    var success: Boolean? = null,
    @SerializedName("total")
    var total: String? = null,
    @SerializedName("totalPages")
    var totalPages: Int? = null,
    @SerializedName("currentCount")
    var currentCount: Int? = null,
    @SerializedName("currentPage")
    var currentPage: Int? = null,
    @SerializedName("limit")
    var limit: Int? = null,
    @SerializedName("data")
    var data: ArrayList<Data>? = null
)

data class Data(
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
    var manager: Managers? = null,
    @SerializedName("user")
    var user: Users? = null,
    @SerializedName("department")
    var department: Department? = null,

)

data class Managers(
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("first_name")
    var first_name: String? = null,
    @SerializedName("last_name")
    var last_name: String? = null,
    @SerializedName("email")
    var email: String? = null
)

data class Users(
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("first_name")
    var first_name: String? = null,
    @SerializedName("last_name")
    var last_name: String? = null,
    @SerializedName("email")
    var email: String? = null
)

data class Department(
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("name")
    var name: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null
)
