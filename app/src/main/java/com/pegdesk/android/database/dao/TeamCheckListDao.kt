package com.pegdesk.android.repository.com.pegdesk.android.database.dao

import androidx.room.*
import com.pegdesk.android.database.dao.BaseDao
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamCheckListEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.TeamChecklistWithAllAttributes

@Dao
interface TeamCheckListDao : BaseDao<TeamCheckListEntity> {

    @Query("SELECT * FROM TeamCheckListEntity")
    fun getAll():List<TeamCheckListEntity>

    @Transaction
    @Query("SELECT * FROM TeamCheckListEntity order by created_at desc")
    fun getAllWithAttributes() : List<TeamChecklistWithAllAttributes>

    @Transaction
    @Query("SELECT * FROM TeamCheckListEntity where is_sync = false")
    fun getAllUnsyncedWithAttributes() : List<TeamChecklistWithAllAttributes>

}