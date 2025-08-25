package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class CompanyEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val company_number: String?,
    var flag: String?
)
