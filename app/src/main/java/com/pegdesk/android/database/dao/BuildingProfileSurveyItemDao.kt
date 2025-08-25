package com.pegdesk.android.repository.com.pegdesk.android.database.dao

import androidx.room.Dao
import com.pegdesk.android.database.dao.BaseDao
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.BuildingProfileAccountEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.BuildingProfileSectionEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.BuildingProfileSurveyItemEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamChecklistSectionEntity
@Dao
interface BuildingProfileSurveyItemDao : BaseDao<BuildingProfileSurveyItemEntity>{
}