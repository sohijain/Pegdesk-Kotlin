package com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.database.entities.UserEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.AccountEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamChecklistSupervisorSectionEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamManagerCheckListSectionEntity

data class TeamManagerCheckListSectionWithAllAttributes (
    @Embedded
    val teamManagerChecklistSection: TeamManagerCheckListSectionEntity,

    @Relation(
        parentColumn = "supervisor_id",
        entityColumn = "user_id"
    )
    val supervisor: UserEntity?,


    @Relation(
        parentColumn = "account_id",
        entityColumn = "id"
    )
    val account: AccountEntity?,
)