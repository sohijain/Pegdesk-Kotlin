package com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.database.entities.UserEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.CompanyEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamCheckListManagerEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamManagerCheckListSectionEntity

data class TeamManagerCheckListDataWithAllAttributes(
    @Embedded val teamCheckListTeamCheckListManagerEntity: TeamCheckListManagerEntity,
    @Relation(
        parentColumn = "manager_id",
        entityColumn = "user_id"
    )
    val manager: UserEntity?,

    @Relation(
        parentColumn = "user_id",
        entityColumn = "user_id"
    )
    val user: UserEntity?,

    @Relation(
        parentColumn = "company_id",
        entityColumn = "id"
    )
    val company: CompanyEntity?,

    @Relation(
        entity = TeamManagerCheckListSectionEntity::class,
        parentColumn = "id",
        entityColumn = "team_checklist_manager_summary_id"
    )
    val teamManagerCheckListSectionEntity: TeamManagerCheckListSectionWithAllAttributes
)
