package com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.database.entities.UserEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.*

data class TeamSupervisorlistWithAllAttributes (

    @Embedded
    val teamCheckListSupervisorEntity: TeamCheckListSupervisorEntity,

    @Relation(
        parentColumn = "account_id",
        entityColumn = "id"
    )
    val account: AccountEntity?,

    @Relation(
        parentColumn = "supervisor_id",
        entityColumn = "user_id"
    )
    val supervisor: UserEntity?,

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
        entity = TeamChecklistSupervisorSectionEntity::class,
        parentColumn = "id",
        entityColumn = "team_checklist_supervisor_summary_id"
    )
    val sections: TeamChecklistSupervisorSectionWithWorker

)