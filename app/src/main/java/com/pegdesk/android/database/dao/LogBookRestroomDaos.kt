package com.pegdesk.android.repository.com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.pegdesk.android.database.dao.BaseDao
import com.pegdesk.android.database.entities.combined.InspectionFormWithAccountInfo
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.LogBookRestroomCommentEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.LogBookRestroomEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.LogBookRestroomLineItemEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.LogBookRestroomSectionEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.LogBookRestroomShiftEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TrainingLogListEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.LogBookRestroomWithAllAttributes

@Dao
interface LogBookRestroomDao : BaseDao<LogBookRestroomEntity> {
    @Transaction
    @Query("SELECT * FROM LogBookRestroomEntity order by created_at desc")
    fun getAll() : List<LogBookRestroomWithAllAttributes>

    @Transaction
    @Query("SELECT * FROM LogBookRestroomEntity where id IN (:idList)")
    fun getWithIds(idList: List<String>): List<LogBookRestroomWithAllAttributes>

    @Transaction
    @Query("select * from LogBookRestroomEntity where is_sync = false")
    fun getUnSynced(): List<LogBookRestroomWithAllAttributes>
}

@Dao
interface LogBookRestroomSectionDao : BaseDao<LogBookRestroomSectionEntity>

@Dao
interface LogBookRestroomLineItemDao : BaseDao<LogBookRestroomLineItemEntity>

@Dao
interface LogBookRestroomCommentDao : BaseDao<LogBookRestroomCommentEntity>{
    @Query("Update LogBookRestroomCommentEntity SET comments = :comments, measure_taken = :measure_taken, restroom = :restroom,discrepancies = :discrepancies, is_Sync = :isSync where id = :id")
    fun updateEditableItems(id:String, comments: String, measure_taken: String, restroom:String,discrepancies:String, isSync:Boolean) : Int
}

@Dao
interface LogBookRestroomShiftDao : BaseDao<LogBookRestroomShiftEntity>
