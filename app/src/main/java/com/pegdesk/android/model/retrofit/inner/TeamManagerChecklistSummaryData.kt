package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.*
import com.pegdesk.android.model.response.Manager
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamCheckListManagerEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamManagerCheckListSectionEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.TeamManagerCheckListDataWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.TeamManagerCheckListSectionWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CompanyData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.SectionData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.UserData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.fromEntity
import com.pegdesk.android.repository.com.pegdesk.android.model.response.fromEntityToUserData
import java.util.Date
import kotlin.math.roundToInt

data class TeamManagerChecklistData(
    @SerializedName("id") var id: String,
    @SerializedName("user_id") var userId: String?,
    @SerializedName("manager_id") var managerId: String,
    @SerializedName("company_id") var companyId: String,
    @SerializedName("year") var year: String,
    @SerializedName("month") var month: String,
    @SerializedName("active_status") var activeStatus: String,
    @SerializedName("created_at") var createdAt: String,
    @SerializedName("updated_at") var updatedAt: String,
    @SerializedName("manager") var manager: Manager? = null,
    @SerializedName("user") var user: UserData? = null,
    @SerializedName("company") var company: CompanyData? = null,
    @SerializedName("sections") var sections: SectionData,
) {
    fun toEntity(isSync: Boolean): TeamManagerCheckListDataWithAllAttributes {


        val teamCheckListManagerEntity =  TeamCheckListManagerEntity(
            id,
            userId,
            managerId,
            companyId,
            year,
            month.toString(),
            activeStatus,
            createdAt,
            updatedAt,
            isSync
        )

        val teamManagerChecklistSection = TeamManagerCheckListSectionEntity(sections.id,id,sections.supervisor_id,sections.cleaning_workers,sections.team_checklist_completed,sections.completed.replace("%","").toDoubleOrNull()?.roundToInt(),sections.account_id,sections.active_status,sections.created_at,sections.updated_at)


        return TeamManagerCheckListDataWithAllAttributes(teamCheckListManagerEntity,manager?.toEntity(),user?.toEntity(),company?.toEntity(),
            TeamManagerCheckListSectionWithAllAttributes(teamManagerChecklistSection, sections.supervisor?.toEntity(),sections.account?.toEntity())
        )
    }

    fun toUpdateJsonObject(): JsonObject {
        val jsonObject = JsonObject()

        val dataArray = JsonArray()

        val itemObject = JsonObject()
        val sectionsJsonObject = JsonObject()
        itemObject.addProperty("id", id)
        itemObject.addProperty("user_id", userId)
        itemObject.addProperty("manager_id", managerId)
        itemObject.addProperty("company_id", companyId)
        itemObject.addProperty("month", month)
        itemObject.addProperty("year", year)
        itemObject.addProperty("active_status", "active")

        sectionsJsonObject.addProperty("id", sections?.id)
        sectionsJsonObject.addProperty("supervisor_id", sections?.supervisor_id)
        sectionsJsonObject.addProperty("cleaning_workers", sections?.cleaning_workers)
        sectionsJsonObject.addProperty(
            "team_checklist_completed",
            sections?.team_checklist_completed
        )
        sectionsJsonObject.addProperty("completed",  sections?.completed)
        sectionsJsonObject.addProperty("account_id",  sections?.account_id)
        sectionsJsonObject.addProperty("active_status", "active")

        itemObject.add("sections", sectionsJsonObject)

        dataArray.add(itemObject)
        jsonObject.add("data", dataArray)

        return jsonObject
    }

}

fun TeamManagerCheckListDataWithAllAttributes.fromEntity(): TeamManagerChecklistData {
    return TeamManagerChecklistData(
        teamCheckListTeamCheckListManagerEntity.id,
        teamCheckListTeamCheckListManagerEntity.user_id,
        teamCheckListTeamCheckListManagerEntity.manager_id,
        teamCheckListTeamCheckListManagerEntity.company_id,
        teamCheckListTeamCheckListManagerEntity.year,
        teamCheckListTeamCheckListManagerEntity.month,
        teamCheckListTeamCheckListManagerEntity.active_status,
        teamCheckListTeamCheckListManagerEntity.created_at,
        teamCheckListTeamCheckListManagerEntity.updated_at,
        manager?.fromEntityToManager(),
        user?.fromEntityToUserData(),
        company?.fromEntity(),
        teamManagerCheckListSectionEntity.fromEntity()
    )
}




