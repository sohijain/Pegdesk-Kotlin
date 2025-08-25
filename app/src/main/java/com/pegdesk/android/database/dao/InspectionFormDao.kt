package com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.pegdesk.android.database.entities.InspectionFormEntity
import com.pegdesk.android.database.entities.combined.InspectionFormWithAccountInfo
import com.pegdesk.android.database.entities.combined.InspectionFormWithAllAttributes
import com.pegdesk.android.database.entities.combined.InspectionFormWithSectionAttributes

@Dao
interface InspectionFormDao : BaseDao<InspectionFormEntity> {

    @Transaction
    @Query("SELECT * FROM InspectionFormEntity")
    fun getInspectionFormsWithAccountInfos(): List<InspectionFormWithAccountInfo>

    @Transaction
    @Query("SELECT * FROM InspectionFormEntity")
    fun getInspectionFormsWithAllAttributes(): List<InspectionFormWithAllAttributes>

    @Query("SELECT COUNT(*) FROM InspectionFormEntity")
    fun count(): Int

    // Corrected: Change ids to List<String>
    @Transaction
    @Query("SELECT * from InspectionFormEntity where form_id in (:ids) and mode=:mode and active_status= 'active'")
    fun getFormsByAccountId(mode: String, ids: List<String>): List<InspectionFormWithAllAttributes>

    // Corrected: Change ids to List<String>
    @Transaction
    @Query("SELECT * from InspectionFormEntity where form_id in (:ids) and mode=:mode and active_status= 'active'")
    fun getOfflineFormsById(mode: String, ids: String): List<InspectionFormWithAllAttributes>

    @Query("SELECT hidden_value, form_category, form_id from InspectionFormEntity where (hidden_value = :hiddenValue or hidden_value is null) and (category_id = :categoryID or category_id is null)")
    fun getFormsByHiddenAndCategory(hiddenValue: Boolean, categoryID: String): List<InspectionFormEntity>

    @Query("DELETE from InspectionFormEntity where form_id in (:ids)")
    fun deleteById(ids: List<String>) // Corrected: Changed from ArrayList<String> to List<String>
}
