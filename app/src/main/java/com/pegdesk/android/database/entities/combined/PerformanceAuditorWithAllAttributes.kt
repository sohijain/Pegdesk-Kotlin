package com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.database.entities.UserEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.*

data class PerformanceAuditorWithAllAttributes (
    @Embedded
    val performanceAuditorEntity: PerformanceAuditorEntity,

    @Relation(
        parentColumn = "user_id",
        entityColumn = "user_id"
    )
    val submittedBy: UserEntity?,

    @Relation(
        parentColumn = "account_id",
        entityColumn = "id"
    )
    val account: AccountEntity?,

    @Relation(
        entity = PerformanceAuditorSectionEntity::class,
        parentColumn = "id",
        entityColumn = "auditor_id"
    )
    val sections: List<PerformanceAuditorSectionWithLineAndMain>?,
)

data class PerformanceAuditorSectionWithLineAndMain (

    @Embedded
    val performanceAuditorSectionEntity: PerformanceAuditorSectionEntity,

    @Relation(
        parentColumn = "auditor_main_table_id",
        entityColumn = "id"
    )
    val performanceAuditorMainTableEntity: PerformanceAuditorMainTableEntity?,

    @Relation(
        parentColumn = "id",
        entityColumn = "auditor_sections_id"
    )
    val lineItems: List<PerformanceAuditorSectionLineItemEntity>,

    )
