package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.JsonObject
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.convertDateToTZFormat
import com.pegdesk.android.convertToUtcTzFormat
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamCheckListManagerEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamManagerCheckListSectionEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.TeamManagerCheckListDataWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.TeamManagerCheckListSectionWithAllAttributes
import java.util.Date

class TeamCheckListManagerSummaryItem(
    var id: String,
    var job: String,
    var supervisor: String,
    var tcCleanWorker: Int,
    var tcTeamCheckListComplete: String,
    var completed: String,
) {
    fun toEntity(selectedMonth: String, selectedYear: String, managerId: String, companyId: String, userId:String): TeamManagerCheckListDataWithAllAttributes {
        val teamCheckListTeamCheckListManagerEntity = TeamCheckListManagerEntity(
            if (id.isNotBlank()) id else PegDeskApp.getLocalID(),
            userId,
            managerId,
            companyId,
            selectedYear,
            selectedMonth,
            "active",
            Date().convertToUtcTzFormat(),
            Date().convertToUtcTzFormat(),
            false
        )

        return TeamManagerCheckListDataWithAllAttributes(teamCheckListTeamCheckListManagerEntity,null,null,null,
            TeamManagerCheckListSectionWithAllAttributes(TeamManagerCheckListSectionEntity(PegDeskApp.getLocalID(),teamCheckListTeamCheckListManagerEntity.id,
                supervisor,tcCleanWorker,tcTeamCheckListComplete.toIntOrNull(),completed.replace("%","").toIntOrNull(), job,"active",Date().convertDateToTZFormat(),Date().convertDateToTZFormat()),null,null)
        )
    }

    fun toCreateJsonObject(selectedMonth: String, selectedYear: String, managerId: String, companyId: String): JsonObject {
        val itemObject = JsonObject()
        itemObject.addProperty("month", selectedMonth)
        itemObject.addProperty("year", selectedYear)
        itemObject.addProperty("manager_id", managerId)
        itemObject.addProperty("company_id", companyId)
        itemObject.addProperty("supervisor_id", supervisor)
        itemObject.addProperty("cleaning_workers", tcCleanWorker)
        itemObject.addProperty("team_checklist_completed", tcTeamCheckListComplete)
        val completedPercentageString = completed
        val numericValue = completedPercentageString.replace("%", "").toFloatOrNull()

// Check if the conversion to a float was successful
        if (numericValue != null) {
            // Insert the numericValue into the "completed" field in your database query
            itemObject.addProperty("completed", numericValue)
        } else {
            // Handle the case where the conversion failed (e.g., invalid input)
        }
        itemObject.addProperty("account_id", job)
        return itemObject
    }
}

fun TeamManagerCheckListDataWithAllAttributes.toCreateJsonObject() :JsonObject{
    val itemObject = JsonObject()
    itemObject.addProperty("month", teamCheckListTeamCheckListManagerEntity.month)
    itemObject.addProperty("year", teamCheckListTeamCheckListManagerEntity.year)
    itemObject.addProperty("manager_id", teamCheckListTeamCheckListManagerEntity.manager_id)
    itemObject.addProperty("company_id", teamCheckListTeamCheckListManagerEntity.company_id)
    itemObject.addProperty("supervisor_id", teamManagerCheckListSectionEntity.teamManagerChecklistSection.supervisor_id)
    itemObject.addProperty("cleaning_workers", teamManagerCheckListSectionEntity.teamManagerChecklistSection.cleaning_workers)
    itemObject.addProperty("team_checklist_completed", teamManagerCheckListSectionEntity.teamManagerChecklistSection.team_checklist_completed)
    val completedPercentageString = teamManagerCheckListSectionEntity.teamManagerChecklistSection.completed

// Check if the conversion to a float was successful
    if (completedPercentageString != null) {
        // Insert the numericValue into the "completed" field in your database query
        itemObject.addProperty("completed", completedPercentageString)
    } else {
        // Handle the case where the conversion failed (e.g., invalid input)
    }
    itemObject.addProperty("account_id", teamManagerCheckListSectionEntity.teamManagerChecklistSection.account_id)
    return itemObject
}