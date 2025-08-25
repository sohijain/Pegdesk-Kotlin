package com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.pegdesk.android.database.entities.UserModeEntity

@Dao
interface UserModeDao:BaseDao<UserModeEntity> {

    @Query("SELECT COUNT(*) FROM UserModeEntity")
    fun count(): Int
}