package com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.pegdesk.android.database.entities.AttachmentEntity

@Dao
interface AttachmentDao : BaseDao<AttachmentEntity>{

    @Query("select * from attachmententity where quote_id = :id")
    fun getAllForQuote(id: String) :List<AttachmentEntity>

}