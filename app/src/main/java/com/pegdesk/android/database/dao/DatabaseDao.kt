package com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.pegdesk.android.database.entities.DatabaseEntity

@Dao
interface DatabaseDao :BaseDao<DatabaseEntity>{

    @Query("SELECT * FROM DatabaseEntity where config_sync_date not null ORDER BY id DESC LIMIT 1")
    fun getLastConfigSyncTime():DatabaseEntity?

    @Query("SELECT * FROM DatabaseEntity where sync_date not null ORDER BY id DESC LIMIT 1")
    fun getLastSyncTime():DatabaseEntity?
}