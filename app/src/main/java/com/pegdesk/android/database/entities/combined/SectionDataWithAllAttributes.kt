package com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.JobCardLineItemEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.JobCardSectionDataEntity


data class SectionDataWithAllAttributes(
    @Embedded
    val sectionDataJobCardEntity: JobCardSectionDataEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "job_core_maps_cards_sections_id"
    )

    val lineItemJobCardEntity: List<JobCardLineItemEntity>
)
