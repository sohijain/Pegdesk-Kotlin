package com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.BuildingProfileSectionEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.BuildingProfileSectionLineItemEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamChecklistLineItemEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamChecklistSectionEntity
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.BuildingSectionLineItem

data class BuildingProfileSectionWithLineItems(
    @Embedded
    val buildingProfileSectionEntity: BuildingProfileSectionEntity,
    @Relation(
        entity = BuildingProfileSectionLineItemEntity::class,
        parentColumn = "id",
        entityColumn = "building_profile_sections_id"
    )
    val lineItems: List<BuildingProfileSectionLineItemEntity>
)