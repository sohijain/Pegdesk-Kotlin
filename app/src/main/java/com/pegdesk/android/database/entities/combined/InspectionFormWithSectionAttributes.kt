package com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.database.entities.InspectionFormEntity
import com.pegdesk.android.database.entities.SectionAttributeEntity

data class InspectionFormWithSectionAttributes(
    @Embedded
    val inspection: InspectionFormEntity,
    @Relation(
        entity = SectionAttributeEntity::class,
        parentColumn = "form_id",
        entityColumn = "inspection_form_id",
    )
    val sections: List<SectionWithLineAttributes>
)

