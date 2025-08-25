package com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class QuestionEntity(

    @PrimaryKey
    val id:String,

    val title:String?,

    val about:String?,

    val category:String?,

    val created_at:String?,

    val updated_at:String?,
)
