package com.pegdesk.android.repository.com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.pegdesk.android.database.dao.BaseDao
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.BuildingProfileSectionEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.BuildingProfileSectionLineItemEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamChecklistSectionEntity
@Dao
interface BuildingProfileSectionLineItemDao : BaseDao<BuildingProfileSectionLineItemEntity>{
    @Query("Delete FROM BuildingProfileSectionLineItemEntity WHERE building_profile_sections_id = :buildingProfileSectionId")
    fun deleleAsPerSectionId(buildingProfileSectionId: String): Int
}