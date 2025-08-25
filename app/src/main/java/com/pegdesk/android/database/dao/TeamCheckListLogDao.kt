package com.pegdesk.android.repository.com.pegdesk.android.database.dao

import androidx.room.*
import com.pegdesk.android.database.dao.BaseDao
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamCheckListLogEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.LogListDataWithAllAttributes

@Dao
interface TeamCheckListLogDao : BaseDao<TeamCheckListLogEntity> {

    @Query("SELECT * FROM TeamCheckListLogEntity order by created_at desc")
    fun getAll():List<LogListDataWithAllAttributes>

    @Transaction
    @Query("select * from TeamCheckListLogEntity where is_sync = false")
    fun getUnSynced(): List<LogListDataWithAllAttributes>

    @Query("Update TeamCheckListLogEntity SET tc_issued = :tcIssued, tc_returned = :tcReturned, returned = :returned, is_sync = :isSync, manager_id = :managerId where id = :id")
    fun updateEditableItems(id:String, tcIssued: Int?, tcReturned: Int?, returned:Double?, managerId:String?, isSync:Boolean) : Int

}