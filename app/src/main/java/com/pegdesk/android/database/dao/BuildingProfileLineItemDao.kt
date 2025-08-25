package com.pegdesk.android.repository.com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.pegdesk.android.database.dao.BaseDao
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.BuildingProfileLineItemEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.BuildingProfileSectionEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.BuildingProfileSectionLineItemEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamChecklistSectionEntity
@Dao
interface BuildingProfileLineItemDao : BaseDao<BuildingProfileLineItemEntity>