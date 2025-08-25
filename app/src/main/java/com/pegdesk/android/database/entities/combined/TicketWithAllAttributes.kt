package com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.database.entities.*

data class TicketWithAllAttributes(
    @Embedded
    val ticket: TicketEntity,
    @Relation(
        parentColumn = "category_id",
        entityColumn = "id"
    )
    val category: CategoryEntity?,
    @Relation(
        parentColumn = "user_id",
        entityColumn = "user_id"
    )
    val user: UserEntity?,
    @Relation(
        parentColumn = "account_id",
        entityColumn = "account_info_id"
    )
    val accountInfo: AccountInfoEntity?,
    @Relation(
        parentColumn = "raised_by_id",
        entityColumn = "user_id"
    )
    val requestorUser: UserEntity?,
    @Relation(
        entity= CommentEntity::class,
        parentColumn = "id",
        entityColumn = "ticket_id"
    )
    val commentsAttributes: List<CommentWithAllAttributes>?,
    @Relation(
        parentColumn = "id",
        entityColumn = "ticket_id"
    )
    val attachmentAttributes: List<AttachmentEntity>?
)


