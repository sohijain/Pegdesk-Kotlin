package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class DeepCleanChartListData (
    @SerializedName("id") var id: Int,
    @SerializedName("subject") var subject: String,
    @SerializedName("message") var message: String,
    @SerializedName("priority") var priority: String,
    @SerializedName("due_on") var due_on: String,
    @SerializedName("is_private") var is_private: Boolean,
    @SerializedName("is_ticket_recur") var is_ticket_recur: String,
    @SerializedName("title") var title: String,
    @SerializedName("selected_week") var selected_week: String,
    @SerializedName("selected_month") var selected_month: String,
    @SerializedName("select_week") var select_week: String,
    @SerializedName("start_date") var start_date: String,
    @SerializedName("end_date") var end_date: String,
    @SerializedName("is_recur") var is_recur: String,
    @SerializedName("frequency") var frequency: String,
    @SerializedName("day") var day: String,
    @SerializedName("area_id") var area_id: String,
    @SerializedName("account_id") var account_id: String,
    @SerializedName("created_by") var created_by: CreatedByDeepClean,
    @SerializedName("assigned_to") var assigned_to: String,
    @SerializedName("category") var category: String,
    @SerializedName("active_status") var active_status: String,
    @SerializedName("created_at") var created_at: String,
    @SerializedName("updated_at") var updated_at: String,
    @SerializedName("scheduled_project") var scheduled_project: Boolean,
    @SerializedName("tag_work") var tag_work: Boolean,
    @SerializedName("building") var building: String,
    @SerializedName("area") var area: String,
    @SerializedName("manager_id") var manager: String,
    @SerializedName("account") var account: AccountDeepClean,
    @SerializedName("manager") var managerSection: ManagerSectionDeepClean,
) : Serializable

data class CreatedByDeepClean(
    @SerializedName("id") var id: String,
    @SerializedName("first_name") var first_name: String,
    @SerializedName("last_name") var last_name: String,
    @SerializedName("email") var email: String,
    @SerializedName("account_timezone") var account_timezone: String,
) : Serializable

data class AccountDeepClean(
    @SerializedName("id") var id: String,
    @SerializedName("name") var name: String,
    @SerializedName("timezone") var timezone: String,
    @SerializedName("company_associated") var company_associated: String,
    @SerializedName("generic_url") var generic_url: String,
) : Serializable

data class ManagerSectionDeepClean(
    @SerializedName("id") val id : String,
    @SerializedName("first_name") val first_name : String,
    @SerializedName("last_name") val last_name : String,
    @SerializedName("email") val email : String,
    @SerializedName("account_timezone") val account_timezone : String,
) : Serializable

//CreateRequestDataClasses
data class CreateDeepCleanScheduleRequestData(
    val frequency: String,
    @SerializedName("select_week")
    val selectWeek: Int,
    val day: String,
    @SerializedName("is_recur")
    val isRecur: String,
    @SerializedName("selected_week")
    val selectedWeek: Int,
    @SerializedName("selected_month")
    val selectedMonth: Int,
    @SerializedName("start_date")
    val startDate: String,
    @SerializedName("end_date")
    val endDate: String
){
    fun toJsonObject(): JsonObject {
        val gson = Gson()
        val scheduleJson = gson.toJsonTree(this).asJsonObject
        return scheduleJson
    }
}

data class CreateDeepCleanReminderRequestData(
    @SerializedName("start_at")
    val startAt: Int,
    val note: String,
    val sort: Int,
    val option: String
){
    fun toJsonObject(): JsonObject {
        val gson = Gson()
        val reminderJson = gson.toJsonTree(this).asJsonObject
        return reminderJson
    }
}

data class CreateDeepCleanScheduleTicketRequestData(
    val title: String,
    val subject: String,
    val message: String,
    val priority: Int,
    @SerializedName("due_on")
    val dueOn: String,
    @SerializedName("is_ticket_recur")
    val isTicketRecur: Boolean,
    @SerializedName("account_id")
    val accountId: String,
    @SerializedName("area_id")
    val areaId: String,
    @SerializedName("created_by")
    val createdBy: String,
    @SerializedName("assigned_to")
    val assignedTo: String,
    val category: String,
    val schedule: CreateDeepCleanScheduleRequestData,
    val reminders: List<CreateDeepCleanReminderRequestData>
) {
    fun toJsonObject(): JsonObject {
        val gson = Gson()
        val scheduleTicketJson = gson.toJsonTree(this).asJsonObject
        return scheduleTicketJson
    }
}
