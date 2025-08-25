package com.pegdesk.android.repository.com.pegdesk.android.database.dao

import androidx.room.*
import com.pegdesk.android.database.dao.BaseDao
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.SelfAuditListEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamCheckListEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.PerformanceAuditorWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.SelfAuditListWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.TeamChecklistWithAllAttributes

@Dao
interface SelfAuditListDao : BaseDao<SelfAuditListEntity> {

    @Query("SELECT * FROM SelfAuditListEntity")
    fun getAll():List<SelfAuditListEntity>

    @Transaction
    @Query("SELECT * FROM SelfAuditListEntity order by created_at desc")
    fun getAllWithAttributes() : List<SelfAuditListWithAllAttributes>

    @Transaction
    @Query("SELECT * FROM SelfAuditListEntity where is_sync = false")
    fun getAllUnsyncedWithAttributes() : List<SelfAuditListWithAllAttributes>

    @Transaction
    @Query("select * from SelfAuditListEntity where is_sync = false")
    fun getUnSynced(): List<SelfAuditListWithAllAttributes>

}