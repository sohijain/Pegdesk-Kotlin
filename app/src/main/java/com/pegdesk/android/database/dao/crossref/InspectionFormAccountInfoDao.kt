package com.pegdesk.android.database.dao.crossref

import androidx.room.Dao
import androidx.room.Query
import com.pegdesk.android.database.dao.BaseDao
import com.pegdesk.android.database.entities.crossref.InspectionFormAccountInfoCrossRef

@Dao
interface InspectionFormAccountInfoDao : BaseDao<InspectionFormAccountInfoCrossRef> {

    @Query("Select * from InspectionFormAccountInfoCrossRef where account_info_id = :accountID")
    fun getFormIdsForAccountID(accountID:String): List<InspectionFormAccountInfoCrossRef>
}