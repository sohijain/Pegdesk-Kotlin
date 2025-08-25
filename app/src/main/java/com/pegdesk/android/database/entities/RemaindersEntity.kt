package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity
data class RemaindersEntity(

    @PrimaryKey
    val id:Int,
    val startAt:String,
    val note :String,
    val sort :Int,
    val option :String
)
