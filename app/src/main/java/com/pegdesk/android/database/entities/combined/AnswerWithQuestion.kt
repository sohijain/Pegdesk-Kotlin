package com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.pegdesk.android.database.entities.AccountInfoEntity
import com.pegdesk.android.database.entities.AnswerEntity
import com.pegdesk.android.database.entities.QuestionEntity
import com.pegdesk.android.database.entities.UserEntity
import com.pegdesk.android.database.entities.crossref.UserAccountInfoCrossRef

data class AnswerWithQuestion (
    @Embedded
    val answer: AnswerEntity,
    @Relation(
        parentColumn = "quiz_id",
        entityColumn = "id",
    )
    val question: QuestionEntity?
)