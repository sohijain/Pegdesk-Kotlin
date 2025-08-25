package com.pegdesk.android.repository.com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.pegdesk.android.database.dao.BaseDao
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.CollectionSpecialistDataEntities
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.SelfAuditAllQuestionsEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.SelfAuditCollectionDataWithQuestions

@Dao
interface SelfAuditSpecialistDataDao : BaseDao<CollectionSpecialistDataEntities> {
    @Transaction
    @Query("Select * from CollectionSpecialistDataEntities order by created_at desc")
    fun getAll(): List<SelfAuditCollectionDataWithQuestions>
}

@Dao
interface SelfAuditAllQuestionsDao : BaseDao<SelfAuditAllQuestionsEntity>