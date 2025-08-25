package com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.*

data class SelfAuditSectionWithLineItems(
    @Embedded
    val section: SelfAuditAuditorSectionsListEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "auditor_sections_id"
    )
    val lineItems: List<AuditorSectionsLineItemsEntity>,

    @Relation(
        parentColumn = "auditor_main_table_id",
        entityColumn = "id"
    )
    val selftAuditMainTable: SelfAuditAuditorMainTableEntity
)