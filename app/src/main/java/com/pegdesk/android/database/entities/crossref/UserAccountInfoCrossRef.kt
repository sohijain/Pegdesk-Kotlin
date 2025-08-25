package com.pegdesk.android.database.entities.crossref

import androidx.room.Entity
import androidx.room.Index

@Entity(primaryKeys = ["user_id", "account_info_id"],
    indices = arrayOf(Index("account_info_id"))
)
data class UserAccountInfoCrossRef(
    val user_id: String,
    val account_info_id: String
)
