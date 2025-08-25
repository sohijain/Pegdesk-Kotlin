package com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.JobCardCoreMapsEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.JobCardNotesDataEntity

data class CoreMapsJobCardDataWithAllAttribute(
    @Embedded
    val coreMapsJobCardEntity: JobCardCoreMapsEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "job_core_maps_cards_core_maps_id"
    )
    val notesDataJobCardEntity: JobCardNotesDataEntity
)
