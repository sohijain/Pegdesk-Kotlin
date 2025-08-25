package com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(indices = [Index(value = ["inspection_id"],unique = true)])
data class FeedbackEntity (

    @PrimaryKey
    val id:String,

    var inspection_id:String,

    val status:String?,

    val created_at:String?,

    val updated_at:String?,

    val active_status:String?,

    val is_sync:Boolean
    )