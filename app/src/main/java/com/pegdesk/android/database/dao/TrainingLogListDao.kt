package com.pegdesk.android.repository.com.pegdesk.android.database.dao

import androidx.room.*
import com.pegdesk.android.database.dao.BaseDao
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamCheckListLogEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TrainingLogListEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.LogListDataWithAllAttributes

@Dao
interface TrainingLogListDao : BaseDao<TrainingLogListEntity> {

    @Query("SELECT * FROM TrainingLogListEntity order by created_at desc")
    fun getAll():List<TrainingLogListEntity>

    @Transaction
    @Query("select * from TrainingLogListEntity where is_sync = false")
    fun getUnSynced(): List<TrainingLogListEntity>

    @Query("Update TrainingLogListEntity SET instructor = :instructor, location = :location, title = :title,date = :date,verification_number = :verification_number, is_Sync = :isSync where id = :id")
    fun updateEditableItems(id:String, instructor: String?, location: String?, title:String?,date:String?, verification_number:String?, isSync:Boolean) : Int

}