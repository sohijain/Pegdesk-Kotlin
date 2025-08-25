package com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.database.entities.AccountInfoEntity
import com.pegdesk.android.database.entities.UserEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.AccountEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamCheckListEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamChecklistSectionEntity

data class TeamChecklistWithAllAttributes (

    @Embedded
    val teamCheckListEntity: TeamCheckListEntity,

    @Relation(
        parentColumn = "account_id",
        entityColumn = "id"
    )
    val account: AccountEntity?,

    @Relation(
        parentColumn = "employee_id",
        entityColumn = "user_id"
    )
    val employee: UserEntity?,

    @Relation(
        parentColumn = "conducted_by",
        entityColumn = "user_id"
    )
    val conductedBy: UserEntity?,

    @Relation(
        entity = TeamChecklistSectionEntity::class,
        parentColumn = "id",
        entityColumn = "team_checklist_id"
    )
    val sections: List<TeamChecklistSectionWithLineItems>

)