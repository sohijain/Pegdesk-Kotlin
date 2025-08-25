package com.pegdesk.android.database.entities.crossref

import androidx.room.Entity
import androidx.room.Index

@Entity(primaryKeys = ["form_id", "account_info_id"],
    indices = arrayOf(Index("account_info_id")))
data class InspectionFormAccountInfoCrossRef(
    val form_id: String,
    val account_info_id: String
)
