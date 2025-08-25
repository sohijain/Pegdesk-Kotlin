package com.pegdesk.android.repository.com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.pegdesk.android.database.dao.BaseDao
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.AccountEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.CompanyEntity

@Dao
interface AccountDao : BaseDao<AccountEntity> {

    @Query("select * from AccountEntity where active_status = :activeStatus")
    fun getAll(activeStatus:String ="active" ): List<AccountEntity>

    @Query("SELECT * FROM AccountEntity WHERE flag = :flag")
    fun getJobByFlag(flag: String): List<AccountEntity>
}