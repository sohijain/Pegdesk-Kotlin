package com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.pegdesk.android.database.entities.RatingTypeEntity
import com.pegdesk.android.database.entities.combined.RatingTypeWithAttributes

@Dao
interface RatingTypeDao : BaseDao<RatingTypeEntity>{

    @Transaction
    @Query("SELECT * FROM RatingTypeEntity")
    fun getRatingTypesWithAttributes(): List<RatingTypeWithAttributes>

    @Query("SELECT COUNT(*) FROM RatingTypeEntity")
    fun count(): Int
}