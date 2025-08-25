package com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.database.entities.UserEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamChecklistSupervisorSectionEntity

data class TeamChecklistSupervisorSectionWithWorker (
    @Embedded
    val teamCheckListSupervisorSectionEntity: TeamChecklistSupervisorSectionEntity,

    @Relation(
        parentColumn = "worker_id",
        entityColumn = "user_id"
    )
    val worker: UserEntity?,
)
