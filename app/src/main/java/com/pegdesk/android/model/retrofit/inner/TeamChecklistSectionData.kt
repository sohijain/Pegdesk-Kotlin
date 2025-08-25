package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamChecklistLineItemEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamChecklistSectionEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.TeamChecklistSectionWithLineItems
import com.pegdesk.android.repository.com.pegdesk.android.views.formsFlow.TeamChecklistActivity
import com.pegdesk.android.views.formsFlow.EditTeamChecklistActivity

data class TeamChecklistSectionData (@SerializedName("id") val id: String,
                                @SerializedName("team_checklist_id") val team_checklist_id: String,
                                @SerializedName("name") val name: String,
                                @SerializedName("checked_count") val checked_count: Int,
                                @SerializedName("total_count") val total_count: Int,
                                @SerializedName("sort") val sort: Int,
                                @SerializedName("active_status") val active_status: String,
                                @SerializedName("created_at") val created_at: String,
                                @SerializedName("updated_at") val updated_at: String,
                                @SerializedName("lineItems") val lineItems: List<TeamChecklistLineItemData>?){
    fun toEntity(): TeamChecklistSectionEntity{
        return TeamChecklistSectionEntity(id,team_checklist_id,name,checked_count,total_count, sort, active_status, created_at, updated_at)
    }

    fun convertToCheckListForCreate() : TeamChecklistActivity.Section {
        return TeamChecklistActivity.Section(name,sort,checked_count,total_count,lineItems?.map({it.convertToCheckListForCreate()}) ?: listOf())
    }

    fun convertToCheckListForUpdate() : EditTeamChecklistActivity.Section {
        return EditTeamChecklistActivity.Section(id, team_checklist_id,name,sort,checked_count,total_count,lineItems?.map({it.convertToCheckListForUpdate()}) ?: listOf())
    }
}

fun TeamChecklistSectionEntity.fromEntity() : TeamChecklistSectionData{
    return TeamChecklistSectionData(id,team_checklist_id,name, checked_count,total_count,sort,active_status,created_at,updated_at, null )
}

fun TeamChecklistSectionWithLineItems.fromEntity(): TeamChecklistSectionData{
    section.let {
        return TeamChecklistSectionData(it.id,it.team_checklist_id,it.name, it.checked_count,it.total_count,it.sort,it.active_status,it.created_at,it.updated_at, lineItems.map { it.fromEntity() } )
    }
}

data class TeamChecklistLineItemData(
    @SerializedName("id") val id: String,
    @SerializedName("team_checklist_section_id") val team_checklist_section_id: String,
    @SerializedName("name") val name: String,
    @SerializedName("sort") val sort: Int,
    @SerializedName("active_status") val active_status: String,
    @SerializedName("created_at") val created_at: String,
    @SerializedName("updated_at") val updated_at: String,
    @SerializedName("is_checked") val is_checked: Boolean
){
    fun toEntity() : TeamChecklistLineItemEntity{
        return TeamChecklistLineItemEntity(id,team_checklist_section_id,name,sort,active_status,created_at,updated_at,is_checked)
    }

    fun convertToCheckListForCreate() : TeamChecklistActivity.LineItem{
        return TeamChecklistActivity.LineItem(name,is_checked,sort)
    }
    fun convertToCheckListForUpdate() : EditTeamChecklistActivity.LineItem{
        return EditTeamChecklistActivity.LineItem(id,team_checklist_section_id,name,is_checked,sort)
    }
}

fun TeamChecklistLineItemEntity.fromEntity() : TeamChecklistLineItemData {
    return TeamChecklistLineItemData(id,team_checklist_section_id,name,sort,active_status,created_at,updated_at,is_checked)
}