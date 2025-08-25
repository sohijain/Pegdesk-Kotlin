package com.pegdesk.android.repository.com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.pegdesk.android.database.dao.BaseDao
import com.pegdesk.android.database.entities.combined.CommentWithAllAttributes
import com.pegdesk.android.database.entities.combined.InspectionFormWithAccountInfo
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.*
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.LogBookRestroomWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.RequestFormWithAllAttributes

@Dao
interface RequestFormsDaos : BaseDao<RequestFormEntity> {
    @Transaction
    @Query("SELECT * FROM RequestFormEntity order by created_at desc")
    fun getAll(): List<RequestFormWithAllAttributes>

    @Transaction
    @Query("select * from RequestFormEntity where is_sync = false")
    fun getUnSynced(): List<RequestFormWithAllAttributes>
}

@Dao
interface RequestFormSectionDao : BaseDao<RequestFormSectionEntity>

@Dao
interface RequestFormLineItemDao : BaseDao<RequestFormLineItemEntity>

