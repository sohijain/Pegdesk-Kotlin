package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.Supervisor
import com.pegdesk.android.model.response.fromEntityToSupervisor
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamManagerCheckListSectionEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.TeamManagerCheckListSectionWithAllAttributes

data class SectionData(
    @SerializedName("id") var id: String,
    @SerializedName("team_checklist_manager_summary_id") val team_checklist_manager_summary_id: String,
    @SerializedName("supervisor_id") var supervisor_id: String,
    @SerializedName("cleaning_workers") var cleaning_workers: Int,
    @SerializedName("team_checklist_completed") var team_checklist_completed: Int,
    @SerializedName("completed") var completed: String,
    @SerializedName("account_id") var account_id: String,
    @SerializedName("active_status") var active_status: String,
    @SerializedName("created_at") val created_at: String,
    @SerializedName("updated_at") val updated_at: String,
    @SerializedName("supervisor") val supervisor: Supervisor?,
    @SerializedName("account") val account: AccountData?,
)

{
    fun toEntity(): TeamManagerCheckListSectionEntity {
        return TeamManagerCheckListSectionEntity(
            id,
            team_checklist_manager_summary_id,
            supervisor_id,
            cleaning_workers,
            team_checklist_completed,
            completed.replace("%","").toIntOrNull(),
            account_id,
            active_status,
            created_at,
            updated_at
        )
    }


}


fun TeamManagerCheckListSectionEntity.fromEntity() : SectionData {
    return SectionData(
        id,
        team_checklist_manager_summary_id,
        supervisor_id,
        cleaning_workers,
        team_checklist_completed ?: 0,
        completed.toString(),
        account_id,
        active_status,
        created_at,
        updated_at,
        null,
        null
    )
}

fun TeamManagerCheckListSectionWithAllAttributes.fromEntity() : SectionData{
    return SectionData(
        teamManagerChecklistSection.id,
        teamManagerChecklistSection.team_checklist_manager_summary_id,
        teamManagerChecklistSection.supervisor_id,
        teamManagerChecklistSection.cleaning_workers,
         teamManagerChecklistSection.team_checklist_completed ?: 0,
        teamManagerChecklistSection.completed.toString(),
        teamManagerChecklistSection.account_id,
        teamManagerChecklistSection.active_status,
        teamManagerChecklistSection.created_at,
        teamManagerChecklistSection.updated_at,
        supervisor?.fromEntityToSupervisor(),
        account?.fromEntity()
    )
}

