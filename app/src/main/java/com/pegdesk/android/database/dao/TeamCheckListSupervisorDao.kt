package com.pegdesk.android.repository.com.pegdesk.android.database.dao

import androidx.room.*
import com.pegdesk.android.database.dao.BaseDao
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamCheckListLogEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamCheckListSupervisorEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.LogListDataWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.TeamSupervisorlistWithAllAttributes

@Dao
interface TeamCheckListSupervisorDao : BaseDao<TeamCheckListSupervisorEntity> {

    @Query("SELECT * FROM TeamCheckListSupervisorEntity order by created_at desc")
    fun getAll(): List<TeamSupervisorlistWithAllAttributes>

    @Transaction
    @Query("select * from TeamCheckListSupervisorEntity where is_sync = false")
    fun getUnSynced(): List<TeamSupervisorlistWithAllAttributes>

    /*@Query("Update TeamCheckListLogEntity SET tc_issued = :tcIssued, tc_returned = :tcReturned, returned = :returned, is_sync = :isSync where id = :id")
    fun updateEditableItems(id:String, tcIssued: Int?, tcReturned: Int?, returned:Int?, isSync:Boolean) : Int
*/
}