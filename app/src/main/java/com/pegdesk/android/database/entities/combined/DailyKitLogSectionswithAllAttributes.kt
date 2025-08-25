package com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Relation
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.DailyKitLogSectionEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.DailyKittyInventoryProductEntity

@Entity
data class DailyKitLogSectionswithAllAttributes(
    @Embedded

    val dailyKitLogSectionEntity: DailyKitLogSectionEntity,

    @Relation(
        parentColumn = "item_id",
        entityColumn = "id"
    )
    val inventoryProductEntity: DailyKittyInventoryProductEntity?


)
