package com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class InspectedByEntity (
    @PrimaryKey
    val id: String,

    val first_name:String?,

    val last_name:String?,

    val role:String?,

    val account_timezone:String?,

    val active_status:String?

    )