package com.pegdesk.android.repository.com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.pegdesk.android.database.dao.BaseDao
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.PerformanceAuditDataEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.PerformanceAuditQuestionEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.PerformanceAuditDataWithQuestions

@Dao
interface PerformanceAuditDataDao : BaseDao<PerformanceAuditDataEntity> {
    @Transaction
    @Query("Select * from PerformanceAuditDataEntity order by created_at desc")
    fun getAll(): List<PerformanceAuditDataWithQuestions>
}

@Dao
interface PerformanceAuditQuestionDao : BaseDao<PerformanceAuditQuestionEntity>