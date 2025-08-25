package com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.pegdesk.android.database.InspectionEntity
import com.pegdesk.android.database.entities.CategoryEntity
import com.pegdesk.android.database.entities.InspectedByEntity

@Dao
interface InspectedByDao: BaseDao<InspectedByEntity>{


}