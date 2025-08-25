package com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class AnswerEntity(
    @PrimaryKey
    val id: String,

    val feedback_id: String?,

    val quiz_id: String?,

    val answer: String?,

    val updated_at: String?,

    val created_at: String?,
)