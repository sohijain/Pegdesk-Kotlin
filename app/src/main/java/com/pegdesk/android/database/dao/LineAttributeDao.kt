package com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.pegdesk.android.database.entities.LineAttributeEntity

@Dao
interface LineAttributeDao : BaseDao<LineAttributeEntity> {

    // Corrected: Change parameter type from ArrayList<String> to List<String>
    @Query("DELETE FROM LineAttributeEntity WHERE id IN (:ids)")
    fun deleteById(ids: List<String>)  // List<String> is used instead of ArrayList<String>
}
