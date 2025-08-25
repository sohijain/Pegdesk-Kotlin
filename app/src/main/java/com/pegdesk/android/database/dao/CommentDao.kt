package com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.pegdesk.android.database.entities.CommentEntity
import com.pegdesk.android.database.entities.combined.CommentWithAllAttributes
import com.pegdesk.android.database.entities.combined.FeedbackWithAnswer

@Dao
interface CommentDao : BaseDao<CommentEntity> {
    @Query("DELETE from CommentEntity where ticket_id in (:ticketIds)")
    fun deleteLocItems(ticketIds: List<String>)


    @Transaction
    @Query("select * from CommentEntity where is_sync = 0")
    fun getUnSynced(): List<CommentWithAllAttributes>
}