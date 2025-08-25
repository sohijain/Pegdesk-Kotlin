package com.pegdesk.android.repository.com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.pegdesk.android.database.dao.BaseDao
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.JobCardEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.BuildingProfileWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.JobCardListWithAllAttribute

@Dao
interface JobCardDao :BaseDao<JobCardEntity>{
    @Query("SELECT * FROM JobCardEntity order by created_at desc")
    fun getAllJobCards():List<JobCardListWithAllAttribute>
    @Transaction
    @Query("SELECT * FROM JobCardEntity where isSync = false")
    fun getAllUnsyncedWithAttributes() : List<JobCardListWithAllAttribute>


}