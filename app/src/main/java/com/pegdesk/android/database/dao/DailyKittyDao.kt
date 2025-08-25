package com.pegdesk.android.repository.com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.pegdesk.android.database.dao.BaseDao
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.DailyKittyEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.DailyKittyListwithAllAttribute
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.JobCardListWithAllAttribute

@Dao
interface DailyKittyDao : BaseDao<DailyKittyEntity> {
    @Query("SELECT * FROM DailyKittyEntity order by created_at desc")
    fun getAllDailyKitty(): List<DailyKittyListwithAllAttribute>

    @Transaction
    @Query("SELECT * FROM DailyKittyEntity where is_sync = false")
        fun getAllUnsyncedDailyKittingAttributes(): List<DailyKittyListwithAllAttribute>

}