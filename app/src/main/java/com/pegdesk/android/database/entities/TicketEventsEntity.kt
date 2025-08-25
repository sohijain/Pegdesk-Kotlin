package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity
data class TicketEventsEntity(

    @PrimaryKey
    val id :Int,
    val scheduleTicketId:String,
    val accountId :String,
    val startTime :String,
    val activestatus:String,
    val createdAt :String,
    val updatedAt :String

)
