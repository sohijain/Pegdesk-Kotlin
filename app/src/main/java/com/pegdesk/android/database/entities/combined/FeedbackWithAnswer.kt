package com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Relation
import com.pegdesk.android.database.entities.AnswerEntity
import com.pegdesk.android.database.entities.FeedbackEntity
import com.pegdesk.android.database.entities.QuestionEntity
import com.pegdesk.android.database.entities.SectionAttributeEntity

data class FeedbackWithAnswer(
    @Embedded
    val feedback: FeedbackEntity,
    @Relation(
        entity = AnswerEntity::class,
        parentColumn = "id",
        entityColumn = "feedback_id",
    )
    val answer: List<AnswerWithQuestion>?
)
