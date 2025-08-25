package com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.database.entities.AttachmentEntity
import com.pegdesk.android.database.entities.LineAttributeEntity
import com.pegdesk.android.database.entities.RatingOptionsAttributeEntity
import com.pegdesk.android.database.entities.RatingTypeEntity

data class LineWithAllAttributes (
    @Embedded
    val lineAttribute: LineAttributeEntity,
    @Relation(
        parentColumn = "rating_option_id",
        entityColumn = "id"
    )
    val ratingOption: RatingOptionsAttributeEntity?,
    @Relation(
        entity= RatingTypeEntity::class,
        parentColumn = "rating_type_id",
        entityColumn = "id"
    )
    val ratingType: RatingTypeWithAttributes?,
    @Relation(
        parentColumn = "id",
        entityColumn = "line_attribute_id"
    )
    val attachments: List<AttachmentEntity>?,

    )