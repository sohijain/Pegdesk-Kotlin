package com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.pegdesk.android.database.entities.CategoryEntity

@Dao
interface CategoryDao : BaseDao<CategoryEntity> {

    @Query("SELECT COUNT(*) FROM CategoryEntity")
    fun count(): Int

   @Query("SELECT * FROM CategoryEntity where active_status = 'active' order by name asc")
    fun getAll(): List<CategoryEntity>
}