package com.pegdesk.android.repository.com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.pegdesk.android.database.dao.BaseDao
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.CompanyEntity

@Dao
interface CompanyDao : BaseDao<CompanyEntity>{
    @Query("SELECT * FROM CompanyEntity")
    fun getAll(): List<CompanyEntity>

    @Query("SELECT * FROM CompanyEntity WHERE flag = :flag")
    fun getCompaniesByFlag(flag: String): List<CompanyEntity>
}