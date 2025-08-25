package com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.database.entities.LineAttributeEntity
import com.pegdesk.android.database.entities.SectionAttributeEntity

data class SectionWithLineAttributes(
    @Embedded val section: SectionAttributeEntity,
    @Relation(
        entity = LineAttributeEntity::class,
        parentColumn = "id",
        entityColumn = "section_id"
    )
    val lineAttributes: List<LineWithAllAttributes>
)