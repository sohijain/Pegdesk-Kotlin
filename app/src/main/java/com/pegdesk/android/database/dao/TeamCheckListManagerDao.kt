package com.pegdesk.android.repository.com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.pegdesk.android.database.dao.BaseDao
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamCheckListManagerEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.TeamManagerCheckListDataWithAllAttributes


@Dao
interface TeamCheckListManagerDao :BaseDao<TeamCheckListManagerEntity> {
    @Query("SELECT * FROM TeamCheckListManagerEntity order by created_at desc")
    fun getAll():List<TeamManagerCheckListDataWithAllAttributes>
    @Query("SELECT * FROM TeamCheckListManagerEntity where is_sync = false")
    fun getUnSynced(): List<TeamManagerCheckListDataWithAllAttributes>


}