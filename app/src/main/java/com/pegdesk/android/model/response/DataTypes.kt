package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class DataTypes(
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
    @SerializedName("manager")
    var manager: Managerss? = null,
    @SerializedName("user")
    var user: Userss? = null,
    @SerializedName("department")
    var department: Departments? = null,

)

data class Managerss(
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("first_name")
    var first_name: String? = null,
    @SerializedName("last_name")
    var last_name: String? = null,
    @SerializedName("email")
    var email: String? = null
)

data class Userss(
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("first_name")
    var first_name: String? = null,
    @SerializedName("last_name")
    var last_name: String? = null,
    @SerializedName("email")
    var email: String? = null
)

data class Departments(
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("name")
    var name: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null
)
