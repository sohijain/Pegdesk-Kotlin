package com.pegdesk.android.repository.com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.pegdesk.android.database.dao.BaseDao
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.PerformanceAuditorEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.PerformanceAuditorMainTableEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.PerformanceAuditorSectionEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.PerformanceAuditorSectionLineItemEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.PerformanceAuditorWithAllAttributes

@Dao
interface PerformanceAuditorDao : BaseDao<PerformanceAuditorEntity> {

    @Transaction
    @Query("Select * from PerformanceAuditorEntity where created_at > :fromDate and created_at< :toDate order by created_at desc")
    fun getAll(fromDate: String, toDate: String): List<PerformanceAuditorWithAllAttributes>

    @Transaction
    @Query("Select * from PerformanceAuditorEntity order by created_at desc")
    fun getAll(): List<PerformanceAuditorWithAllAttributes>
    @Transaction
    @Query("select * from PerformanceAuditorEntity where is_sync = false")
    fun getUnSynced(): List<PerformanceAuditorWithAllAttributes>
}

@Dao
interface PerformanceAuditorSectionEntityDao : BaseDao<PerformanceAuditorSectionEntity>

@Dao
interface PerformanceAuditorSectionLineItemEntityDao : BaseDao<PerformanceAuditorSectionLineItemEntity>

@Dao
interface PerformanceAuditorMainTableEntityDao : BaseDao<PerformanceAuditorMainTableEntity>