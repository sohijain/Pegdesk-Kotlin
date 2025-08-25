package com.pegdesk.android.database.dao.crossref

import androidx.room.Dao
import androidx.room.Query
import com.pegdesk.android.database.dao.BaseDao
import com.pegdesk.android.database.entities.crossref.UserAccountInfoCrossRef

@Dao
interface UserAccountInfoDao:BaseDao<UserAccountInfoCrossRef> {

    @Query("select * from UserAccountInfoCrossRef where user_id = :user_id")
    fun getForUser(user_id: String): List<UserAccountInfoCrossRef>
}