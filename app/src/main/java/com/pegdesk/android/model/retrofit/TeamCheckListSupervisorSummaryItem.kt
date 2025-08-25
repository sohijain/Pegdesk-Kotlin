package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.JsonObject
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.convertDateToIso
import com.pegdesk.android.convertDateToIsoMillis
import com.pegdesk.android.convertDateToServerUploadFormat
import com.pegdesk.android.convertDateToTZFormat
import com.pegdesk.android.convertToUtcTzFormat
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamCheckListSupervisorEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamChecklistSupervisorSectionEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.TeamChecklistSupervisorSectionWithWorker
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.TeamSupervisorlistWithAllAttributes
import java.util.Date

data class TeamCheckListSupervisorSummaryItem(
    var id: String,
    var supervisorId: String,
    var managerId: String,
    var companyId: String,
    var accountId: String,
    var month: Int,
    var year: String,
    var workerId: String? = null,
    var scheduledDate: String?,
    var dateOfCompleted: String?,
    var completed: Boolean?,
    var comments: String?,

    ) {
    fun toEntity(isSync: Boolean, userId: String): TeamSupervisorlistWithAllAttributes {
        val teamCheckListSupervisorEntity = TeamCheckListSupervisorEntity(
            if (id.isNotBlank()) id else PegDeskApp.getLocalID(),
            userId,
            supervisorId,
            managerId,
            companyId,
            month,
            year,
            accountId,
            "active",
            Date().convertToUtcTzFormat(),
            Date().convertToUtcTzFormat(),
            isSync,
        )

        var convertedScheduledDate = scheduledDate
        if(scheduledDate!= null && !scheduledDate!!.contains("T")){
            convertedScheduledDate = scheduledDate!!.convertDateToIsoMillis()
        }

        var convertedDateOfCompleted = dateOfCompleted
        if(dateOfCompleted!= null && !dateOfCompleted!!.contains("T")){
            convertedDateOfCompleted = dateOfCompleted!!.convertDateToIsoMillis()
        }

        val teamChecklistSupervisorSectionWithWorker = TeamChecklistSupervisorSectionWithWorker(
            TeamChecklistSupervisorSectionEntity(
                PegDeskApp.getLocalID(),
                teamCheckListSupervisorEntity.id,
                workerId,
                convertedScheduledDate,
                convertedDateOfCompleted,
                completed,
                comments,
                "active",
                Date().convertToUtcTzFormat(),
                Date().convertToUtcTzFormat(),
                false
            ), null
        )

        return TeamSupervisorlistWithAllAttributes(
            teamCheckListSupervisorEntity,
            null,
            null,
            null,
            null,
            null,
            teamChecklistSupervisorSectionWithWorker
        )
    }

    fun toCreateJsonObject(): JsonObject {
        val itemObject = JsonObject()
        itemObject.addProperty("supervisor_id", supervisorId)
        itemObject.addProperty("manager_id", managerId)
        itemObject.addProperty("company_id", companyId)
        itemObject.addProperty("account_id", accountId)
        itemObject.addProperty("month", month)
        itemObject.addProperty("year", year)
        itemObject.addProperty("worker_id", workerId)
        itemObject.addProperty("scheduled_date", scheduledDate?.convertDateToServerUploadFormat())
        itemObject.addProperty("date_of_completed", dateOfCompleted?.convertDateToServerUploadFormat())
        itemObject.addProperty("completed", completed)
        itemObject.addProperty("comments", comments)
        return itemObject;
    }
    /* fun toEntity() : TeamCheckListSupervisorEntity{
         return TeamCheckListSupervisorEntity()
     }*/
}

fun TeamSupervisorlistWithAllAttributes.fromEntityToSummary(): TeamCheckListSupervisorSummaryItem {
    return TeamCheckListSupervisorSummaryItem(
        teamCheckListSupervisorEntity.id,
        teamCheckListSupervisorEntity.supervisor_id,
        teamCheckListSupervisorEntity.manager_id,
        teamCheckListSupervisorEntity.company_id,
        teamCheckListSupervisorEntity.account_id,
        teamCheckListSupervisorEntity.month,
        teamCheckListSupervisorEntity.year,
        sections.teamCheckListSupervisorSectionEntity.worker_id,
        sections.teamCheckListSupervisorSectionEntity.scheduled_date,
        sections.teamCheckListSupervisorSectionEntity.date_of_completed,
        sections.teamCheckListSupervisorSectionEntity.completed,
        sections.teamCheckListSupervisorSectionEntity.comments,
    )
}
