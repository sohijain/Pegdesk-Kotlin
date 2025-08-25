package com.pegdesk.android.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*

@Entity
data class DatabaseEntity(
    @PrimaryKey(autoGenerate = true)
    val id:Int,
    @ColumnInfo(name = "sync_date")
    val syncDate: Date?,
    @ColumnInfo(name = "config_sync_date")
    val configSyncDate: Date?
)
