package com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamChecklistLineItemEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamChecklistSectionEntity

data class TeamChecklistSectionWithLineItems(
    @Embedded
    val section: TeamChecklistSectionEntity,
    @Relation(
        entity = TeamChecklistLineItemEntity::class,
        parentColumn = "id",
        entityColumn = "team_checklist_section_id"
    )
    val lineItems: List<TeamChecklistLineItemEntity>
)