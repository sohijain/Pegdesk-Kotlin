package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName

class DeepCleanMainChartListData(
    @SerializedName("id") var id: Int,
    @SerializedName("subject") var subject: String,
    @SerializedName("message") var message: String,
    @SerializedName("priority") var priority: Int,
    @SerializedName("due_on") var due_on: String,
    @SerializedName("is_private") var is_private: Boolean,
    @SerializedName("is_ticket_recur") var is_ticket_recur: Boolean,
    @SerializedName("title") var title: String,
    @SerializedName("building") var building: String,
    @SerializedName("area") var area: String,
    @SerializedName("account") var account: AccountDeepCleanMainChart,
    @SerializedName("manager") var manager: ManagerDeepCleanMainChart,
    @SerializedName("monthlyCounts") var monthlyCounts: MonthlyCountsDeepCleanMainChart,
    @SerializedName("totalMonthCount") var totalMonthCount: Int,
)

data class AccountDeepCleanMainChart(
    @SerializedName("id") var id: Int,
    @SerializedName("address") var address: AddressDeepCleanMainChart,
)

data class MonthlyCountsDeepCleanMainChart(
    @SerializedName("January")
    val january: Int?,
    @SerializedName("February")
    val february: Int?,
    @SerializedName("March")
    val march: Int?,
    @SerializedName("April")
    val april: Int?,
    @SerializedName("May")
    val may: Int?,
    @SerializedName("June")
    val june: Int?,
    @SerializedName("July")
    val july: Int?,
    @SerializedName("August")
    val august: Int?,
    @SerializedName("September")
    val september: Int?,
    @SerializedName("October")
    val october: Int?,
    @SerializedName("November")
    val november: Int?,
    @SerializedName("December")
    val december: Int?,
)

data class ManagerDeepCleanMainChart(
    @SerializedName("id") var id: Int,
    @SerializedName("first_name") var first_name: String,
    @SerializedName("last_name") var last_name: String,
    @SerializedName("email") var email: String,
)

data class AddressDeepCleanMainChart(
    @SerializedName("id") var id: Int,
    @SerializedName("state") var state: String,
    @SerializedName("country") var country: String,
    @SerializedName("formatted_address") var formatted_address: String,
)