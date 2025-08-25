package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamCheckListEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.TeamChecklistWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AccountData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.UserData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.fromEntity
import com.pegdesk.android.repository.com.pegdesk.android.model.response.fromEntityToUserData
import com.pegdesk.android.repository.com.pegdesk.android.views.formsFlow.TeamChecklistActivity
import com.pegdesk.android.views.formsFlow.EditTeamChecklistActivity
import java.io.Serializable
import java.util.Date

data class TeamCheckListData(
    @SerializedName("id") val id: String,
    @SerializedName("user_id") val user_id: String?,
    @SerializedName("account_id") val account_id: String,
    @SerializedName("employee_name") val employee_id: String,
    @SerializedName("conducted_by") val conducted_by: String,
    @SerializedName("date") val date: String,
    @SerializedName("specialist") val specialist: String,
    @SerializedName("comments") val comments: String,
    @SerializedName("score") val score: Int,
    @SerializedName("score_of") val score_of: Int,
    @SerializedName("percentage") val percentage: Double,
    @SerializedName("goal") val goal: String,
    @SerializedName("location") val location: String,
    @SerializedName("active_status") val active_status: String,
    @SerializedName("created_at") val created_at: String,
    @SerializedName("updated_at") val updated_at: String,
    @SerializedName("user") val user: UserData?,
    @SerializedName("account") val account: AccountData?,
    @SerializedName("conductedBy") val conductedBy: UserData?,
    @SerializedName("sections") val sections: List<TeamChecklistSectionData>?,
    @SerializedName("conducted_worker_id") var conducted_worker_id: String?,
    @SerializedName("conducted_worker_name") var conducted_worker_name: String?,
    @SerializedName("employee") var employee: UserData? = null
)

{
    fun toEntity(is_sync:Boolean = true): TeamCheckListEntity {
        return TeamCheckListEntity(
            id,
            user_id,
            account_id,
            employee_id,
            conducted_by,
            date,
            specialist,
            comments,
            score.toInt(),
            score_of.toInt(),
            percentage,
            goal,
            location,
            active_status,
            created_at,
            updated_at,
            conducted_worker_id,
            conducted_worker_name,
            is_sync

        )
    }

    fun convertToCheckListForCreate() : TeamChecklistActivity.ChecklistData {
        return TeamChecklistActivity.ChecklistData(
            account_id.toInt(),
            employee_id,
            conducted_by.toInt(),
            date,
            specialist,
            comments,
            score,
            score_of,
            percentage,
            goal,
            location,
            sections?.map { it.convertToCheckListForCreate() } ?: listOf())
    }

    fun convertToCheckListForUpdate() : EditTeamChecklistActivity.ChecklistData {
        return EditTeamChecklistActivity.ChecklistData(
            id,
            user_id,
            account_id.toInt(),
          //  employee_id.toIntOrNull() ?: 0,
            employee_id,
            conducted_by.toInt(),
            date,
            specialist,
            comments,
            score,
            score_of,
            percentage,
            goal,
            location,
            sections?.map { it.convertToCheckListForUpdate() } ?: listOf())
    }
}



/*data class AssessmentData(
    @SerializedName("id") val id: Int,
    @SerializedName("user_id") val user_id: String,
    @SerializedName("account_id") val account_id: String,
    @SerializedName("employee_id") val employee_id: String,
    @SerializedName("conducted_by") val conducted_by: String,
    @SerializedName("date") val date: String,
    @SerializedName("specialist") val specialist: String,
    @SerializedName("comments") val comments: String,
    @SerializedName("score") val score: Int,
    @SerializedName("score_of") val score_of: Int,
    @SerializedName("percentage") val percentage: Double,
    @SerializedName("goal") val goal: String,
    @SerializedName("location") val location: String,
    @SerializedName("active_status") val active_status: String,
    @SerializedName("created_at") val created_at: String,
    @SerializedName("updated_at") val updated_at: String,
    @SerializedName("user") val user: UserData,
    @SerializedName("employee") val employee: UserData,
    @SerializedName("account") val account: AccountData,
    @SerializedName("conductedBy") val conductedBy: UserData,
    @SerializedName("sections") val sections: List<TeamChecklistSectionData> // Change the type to match the actual data structure
)*/

data class UserData(
    @SerializedName("id") val id: String,
    @SerializedName("first_name") val first_name: String,
    @SerializedName("last_name") val last_name: String,
    @SerializedName("email") val email: String,
    @SerializedName("photo_urls") val photo_urls: Map<String, String>
) : Serializable

fun TeamCheckListEntity.fromEntity() : TeamCheckListData{
    return TeamCheckListData(id, user_id,
        account_id,
        employee_id ?:"",
        conducted_by,
        date,
        specialist,
        comments,
        score,
        score_of,
        percentage,
        goal,
        location,
        active_status,
        created_at,
        updated_at,
        null,
        null,
        null,
        null,
        conducted_worker_id,
        conducted_worker_name,
        null )
}
data class AccountData(
    @SerializedName("id") val id: String,
    @SerializedName("active_status") val active_status: String,
    @SerializedName("account_number") val account_number: String,
    @SerializedName("timezone") val timezone: String? = null, // Provide default value as per your needs
    @SerializedName("name") val name: String
):Serializable

fun TeamChecklistWithAllAttributes.fromEntity() : TeamCheckListData{
    return TeamCheckListData(teamCheckListEntity.id, teamCheckListEntity.user_id,
        teamCheckListEntity.account_id,
        teamCheckListEntity.employee_id?: "",
        teamCheckListEntity.conducted_by,
        teamCheckListEntity.date,
        teamCheckListEntity.specialist,
        teamCheckListEntity.comments,
        teamCheckListEntity.score,
        teamCheckListEntity.score_of,
        teamCheckListEntity.percentage,
        teamCheckListEntity.goal,
        teamCheckListEntity.location,
        teamCheckListEntity.active_status,
        teamCheckListEntity.created_at,
        teamCheckListEntity.updated_at,
        null,
        account?.fromEntity(),
        conductedBy?.fromEntityToUserData(),
        sections.map { it.fromEntity() },
        teamCheckListEntity.conducted_worker_id,
        teamCheckListEntity.conducted_worker_name,
        employee?.fromEntityToUserData() )
}