package com.pegdesk.android.repository.com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.pegdesk.android.database.dao.BaseDao
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.BuildingProfileSectionEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamChecklistSectionEntity
@Dao
interface BuildingProfileSectionDao : BaseDao<BuildingProfileSectionEntity> {
    @Query("SELECT * FROM BuildingProfileSectionEntity WHERE building_profile_id = :buildingProfileId")
    fun getAllRelatedSections(buildingProfileId: String): List<BuildingProfileSectionEntity>

    @Query("Delete FROM BuildingProfileSectionEntity WHERE building_profile_id = :buildingProfileId")
    fun deleteAsPerBuildingProfileId(buildingProfileId: String)
}