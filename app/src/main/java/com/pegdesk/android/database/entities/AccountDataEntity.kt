package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AddressDatas

@Entity
data class AccountDataEntity (
    @PrimaryKey
    val id: String?,
    val active_status: String?,
    val account_number: String?,
    val timezone: String?,
    val name: String?,
)
