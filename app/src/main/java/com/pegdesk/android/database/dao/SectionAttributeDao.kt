package com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.pegdesk.android.database.entities.SectionAttributeEntity
import com.pegdesk.android.database.entities.combined.SectionWithLineAttributes

@Dao
interface SectionAttributeDao : BaseDao<SectionAttributeEntity> {

    @Transaction
    @Query("SELECT * FROM SectionAttributeEntity")
    fun getSectionWithLineAttributes(): List<SectionWithLineAttributes>

    // Change from ArrayList<String> to List<String>
    @Query("DELETE FROM SectionAttributeEntity WHERE id IN (:ids)")
    fun deleteById(ids: List<String>)  // List<String> is preferred
}
