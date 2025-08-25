package com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.database.entities.*
import com.pegdesk.android.database.entities.combined.CommentWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.CreatedByEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.RemaindersEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.ScheduleTicketEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TicketEventsEntity

data class ScheduleTicketWithAllAttributes(

    @Embedded
    val ticket: ScheduleTicketEntity,
    @Relation(
        parentColumn = "category",
        entityColumn = "id"
    )

    val createdByEntity: CreatedByEntity?,
    @Relation(
        parentColumn = "id",
        entityColumn = "ticket_id"
    )

    val attachmentAttributes: List<AttachmentEntity>?,

    @Relation(
        parentColumn = "id",
        entityColumn = "id"
    )

    val remaindersEntity: List<RemaindersEntity>,

    @Relation(
        parentColumn = "id",
        entityColumn = "scheduleTicketId"
    )

    val ticketEventsEntity: List<TicketEventsEntity>,
    @Relation(
        parentColumn = "account_id",
        entityColumn = "account_info_id"
    )
    val accountInfoEntity: AccountInfoEntity,
    @Relation(
        parentColumn = "account_id",
        entityColumn = "user_id"
    )
    val requestorUser: UserEntity?,
    @Relation(
        entity = CommentEntity::class,
        parentColumn = "id",
        entityColumn = "ticket_id"
    )
    val commentsAttributes: List<CommentWithAllAttributes>?

)
