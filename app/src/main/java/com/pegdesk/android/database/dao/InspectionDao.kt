package com.pegdesk.android.database.dao


import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.pegdesk.android.database.InspectionEntity
import com.pegdesk.android.database.entities.combined.InspectionWithInspectionForm

@Dao
interface InspectionDao : BaseDao<InspectionEntity> {

    @Transaction
    @Query("""
    SELECT * FROM InspectionEntity 
    WHERE mode = :mode 
    AND (active_status != 'deleted' OR active_status IS NULL)
    ORDER BY updated_at DESC
""")
    fun getAll(mode: String): List<InspectionWithInspectionForm>

    @Transaction
    @Query("SELECT * FROM InspectionEntity where mode = :mode  and active_status = :status")
    fun getAllPendingInspection(mode: String, status: String): List<InspectionWithInspectionForm>

    @Transaction
    @Query("SELECT * FROM InspectionEntity WHERE mode = :mode and  created_at BETWEEN :startDate AND :endDate")
    fun getDataBetweenTwoDates(mode: String, startDate: String, endDate: String): List<InspectionWithInspectionForm>

    @Transaction
    @Query("SELECT * FROM InspectionEntity where mode = :mode and account_id = :account_id and active_status = :activeStatus order by updated_at desc LIMIT 3")
    fun getRecentInspectionForm(mode: String, account_id: String, activeStatus: String): List<InspectionWithInspectionForm>

    @Transaction
    @Query("SELECT * FROM InspectionEntity where mode = :mode and id = :id")
    fun getById(id: String, mode: String): List<InspectionWithInspectionForm>

    @Query("SELECT count(*) FROM InspectionEntity")
    fun getCount(): Int

    @Transaction
    @Query("SELECT * FROM InspectionEntity where id = :id")
    fun getOne(id: String): InspectionWithInspectionForm

    @Transaction
    @Query("select * from InspectionEntity where is_sync = 0")
    fun getToSyncItems(): List<InspectionWithInspectionForm>

    @Query("update InspectionEntity set is_sync = :sync where id = :inspectionId")
    fun updateSync(inspectionId: String, sync: Boolean)

    // Change ArrayList<String> to List<String>
    @Query("delete from InspectionEntity where id in (:ids)")
    fun deleteById(ids: List<String>) // Use List<String> instead of ArrayList<String>

    @Query("DELETE FROM InspectionEntity WHERE id = :inspectionId")
    suspend fun deleteByInspectionId(inspectionId: String)

    @Query("UPDATE InspectionEntity SET active_status = 'deleted', is_sync = 0 WHERE id = :inspectionId")
    suspend fun markAsDeletedLocally(inspectionId: String)

    @Transaction
    @Query("SELECT * FROM InspectionEntity WHERE active_status = 'deleted' AND is_sync = 0")
    fun getDeletedInspections(): List<InspectionWithInspectionForm>

}
