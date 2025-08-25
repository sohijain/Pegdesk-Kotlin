package com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.database.entities.RatingOptionsAttributeEntity
import com.pegdesk.android.database.entities.RatingTypeEntity

data class RatingTypeWithAttributes(
    @Embedded val ratingType: RatingTypeEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "rating_type_id"
    )
    val ratingOptionsAttributes: List<RatingOptionsAttributeEntity>?
)
