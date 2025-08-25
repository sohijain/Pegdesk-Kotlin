package com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.pegdesk.android.database.entities.CriteriaEntity

@Dao
interface CriteriaDao :BaseDao<CriteriaEntity>{

    @Query("SELECT * FROM CriteriaEntity where activeStatus = 'active' order by name asc")
    fun getAll(): List<CriteriaEntity>
}