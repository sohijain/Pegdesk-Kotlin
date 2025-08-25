package com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.pegdesk.android.database.entities.FeedbackEntity
import com.pegdesk.android.database.entities.combined.FeedbackWithAnswer

@Dao
interface FeedbackDao:BaseDao<FeedbackEntity> {

    @Transaction
    @Query("select * from feedbackentity where inspection_id = :inspectionId")
    fun getByInspectionID(inspectionId: String) :FeedbackWithAnswer?

    @Transaction
    @Query("select * from feedbackentity where is_sync = 0")
    fun getUnSynced(): List<FeedbackWithAnswer>

    // ✅ ADD: Safe to add - different purpose (delete vs get)
    @Query("DELETE FROM FeedbackEntity WHERE inspection_id = :inspectionId")
    suspend fun deleteByInspectionId(inspectionId: String)
}