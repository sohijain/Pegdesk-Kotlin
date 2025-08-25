package com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.database.entities.UserEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.PerformanceAuditDataEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.PerformanceAuditQuestionEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.PerformanceAuditorEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.PerformanceAuditorSectionEntity

data class PerformanceAuditDataWithQuestions (

    @Embedded
    val entity: PerformanceAuditDataEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "auditor_main_table_id"
    )
    val questions: List<PerformanceAuditQuestionEntity>?,
)