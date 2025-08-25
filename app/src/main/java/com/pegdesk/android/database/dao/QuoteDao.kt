package com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.pegdesk.android.database.entities.QuoteEntity

@Dao
interface QuoteDao : BaseDao<QuoteEntity> {

    @Query("SELECT * FROM QuoteEntity")
    fun getAll(): List<QuoteEntity>

    // Change ArrayList<String> to List<String>
    @Query("DELETE FROM QuoteEntity WHERE id IN (:ids)")
    fun deleteForIds(ids: List<String>) // Use List<String> instead of ArrayList<String>
}
