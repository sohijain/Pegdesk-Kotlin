package com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.*

data class SelfAuditCollectionDataWithQuestions(

    @Embedded
    val entity: CollectionSpecialistDataEntities,

    @Relation(
        parentColumn = "id",
        entityColumn = "auditor_main_table_id"
    )
    val questions: List<SelfAuditAllQuestionsEntity>?,
)