package com.pegdesk.android.repository.com.pegdesk.android.database.dao

import androidx.room.*
import com.pegdesk.android.database.dao.BaseDao
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.BuildingProfileEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.BuildingProfileWithAllAttributes

@Dao
interface BuildingProfileDao : BaseDao<BuildingProfileEntity> {

    @Query("SELECT * FROM BuildingProfileEntity")
    fun getAll():List<BuildingProfileEntity>

    @Transaction
    @Query("SELECT * FROM BuildingProfileEntity order by created_at desc")
    fun getAllWithAttributes() : List<BuildingProfileWithAllAttributes>

    @Transaction
    @Query("SELECT * FROM BuildingProfileEntity where is_sync = false")
    fun getAllUnsyncedWithAttributes() : List<BuildingProfileWithAllAttributes>


}