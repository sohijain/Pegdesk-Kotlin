package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName
import java.io.Serializable
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.model.response.Manager
import com.pegdesk.android.model.response.Supervisor
import com.pegdesk.android.model.response.fromEntityToManager
import com.pegdesk.android.model.response.fromEntityToSupervisor
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.*
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.TeamChecklistSupervisorSectionWithWorker
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.TeamChecklistWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.TeamSupervisorlistWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AccountData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CompanyData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.UserData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.fromEntity
import com.pegdesk.android.repository.com.pegdesk.android.model.response.fromEntityToUserData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.TeamCheckListSupervisorSummaryItem

data class TeamCheckListSupervisorData(
    @SerializedName("id") val id: String,
    @SerializedName("user_id") val user_id: String?,
    @SerializedName("supervisor_id") val supervisor_id: String,
    @SerializedName("manager_id") val manager_id: String,
    @SerializedName("company_id") val company_id: String,
    @SerializedName("month") val month: Int,
    @SerializedName("year") val year: String,
    @SerializedName("account_id") val account_id: String,
    @SerializedName("active_status") val active_status: String,
    @SerializedName("created_at") val created_at: String,
    @SerializedName("updated_at") val updated_at: String,
    @SerializedName("sections") val sections: TeamCheckListSupervisorSection,
    @SerializedName("supervisor") val supervisor: Supervisor?,
    @SerializedName("user") val user: UserData?,
    @SerializedName("manager") val manager: Manager?,
    @SerializedName("company") val company: CompanyData?,
    @SerializedName("account") val account: AccountData?
) {
    fun toEntity(isSync: Boolean): TeamSupervisorlistWithAllAttributes {
        val teamCheckListSupervisorEntity =  TeamCheckListSupervisorEntity(
            id,
            user_id,
            supervisor_id,
            manager_id,
            company_id,
            month, year, account_id,
            active_status,
            created_at, updated_at, isSync
        )
        val account = account?.toEntity()
        val supervisor = supervisor?.toEntity()
        val manager = manager?.toEntity()
        val user = user?.toEntity()
        val company = company?.toEntity()
        val sections = sections.toEntity(isSync)

        return TeamSupervisorlistWithAllAttributes(teamCheckListSupervisorEntity,account,supervisor,manager,user,company,sections)
    }

    fun toRequestJsonObject(): JsonObject {
        val jsonObject = JsonObject()
        jsonObject.addProperty("id", id)
        jsonObject.addProperty("supervisor_id", supervisor_id)
        jsonObject.addProperty("manager_id", manager_id)
        jsonObject.addProperty("company_id", company_id)
        jsonObject.addProperty("month", month)
        jsonObject.addProperty("year",year)
        jsonObject.addProperty("account_id", account_id)
        jsonObject.addProperty("active_status", active_status)
        jsonObject.addProperty("created_at", created_at)
        jsonObject.addProperty("updated_at", updated_at)

        val sectionsJsonObject = JsonObject()
        sectionsJsonObject.addProperty("id", sections.id)
        sectionsJsonObject.addProperty(
            "team_checklist_supervisor_summary_id",
            id
        )
        sectionsJsonObject.addProperty("worker_id", sections.worker_id)
        sectionsJsonObject.addProperty("scheduled_date",sections.scheduled_date)

        if (sections.completed ?: false) {
            sectionsJsonObject.addProperty("completed", true)
            sectionsJsonObject.addProperty(
                "date_of_completed",
                sections.date_of_completed)
        } else {
            sectionsJsonObject.addProperty("completed", false)
            //Need to change logic here
/*
            sectionsJsonObject.addProperty(
                "date_of_completed",
                "null")
*/
        }
        sectionsJsonObject.addProperty("comments", sections.comments)
        sectionsJsonObject.addProperty(
            "active_status",
           sections.active_status
        )
        sectionsJsonObject.addProperty("created_at", sections.created_at)
        sectionsJsonObject.addProperty("updated_at", sections.updated_at)

        jsonObject.add("sections", sectionsJsonObject)

        return jsonObject
    }
}

data class TeamCheckListSupervisorSection(
    @SerializedName("id") val id: String,
    @SerializedName("team_checklist_supervisor_summary_id") val team_checklist_supervisor_summary_id: String,
    @SerializedName("worker_id") val worker_id: String?,
    @SerializedName("scheduled_date") val scheduled_date: String?,
    @SerializedName("date_of_completed") val date_of_completed: String?,
    @SerializedName("completed") val completed: Boolean?,
    @SerializedName("comments") val comments: String?,
    @SerializedName("active_status") val active_status: String,
    @SerializedName("created_at") val created_at: String,
    @SerializedName("updated_at") val updated_at: String,
    @SerializedName("worker") val worker: UserData?
) {
    fun toEntity(isSync: Boolean): TeamChecklistSupervisorSectionWithWorker {
        val section =  TeamChecklistSupervisorSectionEntity(
            id.toString(),
            team_checklist_supervisor_summary_id,
            worker_id,
            scheduled_date,
            date_of_completed,
            completed,
            comments,
            active_status,
            created_at,
            updated_at,
            isSync
        )
        val worker = worker?.toEntity()
        return  TeamChecklistSupervisorSectionWithWorker(section,worker)
    }
}


fun TeamChecklistSupervisorSectionEntity.fromEntity(): TeamCheckListSupervisorSection {
    return TeamCheckListSupervisorSection(
        id,
        team_checklist_supervisor_summary_id,
        worker_id,
        scheduled_date,
        date_of_completed,
        completed,
        comments,
        active_status,
        created_at,
        updated_at,
        null
    )
}

fun TeamChecklistSupervisorSectionWithWorker.fromEntity(): TeamCheckListSupervisorSection {
    return TeamCheckListSupervisorSection(
        teamCheckListSupervisorSectionEntity.id,
        teamCheckListSupervisorSectionEntity.team_checklist_supervisor_summary_id,
        teamCheckListSupervisorSectionEntity.worker_id,
        teamCheckListSupervisorSectionEntity.scheduled_date,
        teamCheckListSupervisorSectionEntity.date_of_completed,
        teamCheckListSupervisorSectionEntity.completed,
        teamCheckListSupervisorSectionEntity.comments,
        teamCheckListSupervisorSectionEntity.active_status,
        teamCheckListSupervisorSectionEntity.created_at,
        teamCheckListSupervisorSectionEntity.updated_at,
        worker?.fromEntityToUserData()
    )
}


data class Accounts(
    @SerializedName("id") val id: String,
    @SerializedName("active_status") val active_status: String,
    @SerializedName("account_number") val account_number: String,
    @SerializedName("timezone") val timezone: String,
    @SerializedName("name") val name: String
) : Serializable

fun TeamSupervisorlistWithAllAttributes.fromEntity(): TeamCheckListSupervisorData {
    return TeamCheckListSupervisorData(
        teamCheckListSupervisorEntity.id,
        teamCheckListSupervisorEntity.user_id,
        teamCheckListSupervisorEntity.supervisor_id,
        teamCheckListSupervisorEntity.manager_id,
        teamCheckListSupervisorEntity.company_id,
        teamCheckListSupervisorEntity.month,
        teamCheckListSupervisorEntity.year,
        teamCheckListSupervisorEntity.account_id,
        teamCheckListSupervisorEntity.active_status,
        teamCheckListSupervisorEntity.created_at!!,
        teamCheckListSupervisorEntity.updated_at!!,
        sections.fromEntity(),
        supervisor!!.fromEntityToSupervisor(),
        user!!.fromEntityToUserData(),
        manager!!.fromEntityToManager(),
        company!!.fromEntity(),
        account!!.fromEntity()
    )
}

data class Worker(
    @SerializedName("id") val id: String,
    @SerializedName("first_name") val first_name: String,
    @SerializedName("last_name") val last_name: String,
    @SerializedName("email") val email: String,
    @SerializedName("photo_urls") val photo_urls: Map<String, String>
) : Serializable

