package com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.database.entities.*

data class CommentWithAllAttributes (
    @Embedded
    val comment: CommentEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "comment_id",
    )
    val attachmentAttributes: List<AttachmentEntity>?,
    @Relation(
        parentColumn = "user_id",
        entityColumn = "user_id",
    )
    val user: UserEntity?
)