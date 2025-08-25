package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity
data class AccountEntity (
    @PrimaryKey
    val id: String,
    val active_status: String?,
    val account_number: String?,
    val timezone: String? = null,
    val name: String,
    var flag: String?
)
