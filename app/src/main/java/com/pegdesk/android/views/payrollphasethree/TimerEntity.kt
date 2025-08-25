package com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "timer")
data class TimerEntity(
    @PrimaryKey val id: Int = 1,
    val elapsedTimeSeconds: Long = 0
)