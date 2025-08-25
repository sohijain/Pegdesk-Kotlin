package com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.database.entities.*
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamCheckListLogEntity

data class LogListDataWithAllAttributes (
    @Embedded val teamCheckListLogEntity: TeamCheckListLogEntity,
    @Relation(
        parentColumn = "manager_id",
        entityColumn = "user_id"
    )
    val manager: List<UserEntity>
)