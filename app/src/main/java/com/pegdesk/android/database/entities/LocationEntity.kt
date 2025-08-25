package com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class LocationEntity (
    @PrimaryKey
    val id:String,

    val latitude: Double?,

    val longitude: Double?,

    val address: String?,

    val formatted_address: String?,

    val city: String?,

    val state: String?,

    val country: String?,

    val zip: String?,

    val timezone: String?,

    val created_at: String?,

    val updated_at: String?

    )
