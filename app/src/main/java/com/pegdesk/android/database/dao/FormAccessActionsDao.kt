package com.pegdesk.android.repository.com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.pegdesk.android.database.dao.BaseDao
import com.pegdesk.android.database.entities.combined.InspectionWithInspectionForm
import com.pegdesk.android.model.retrofit.inner.FormAccessActions
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.FormAccessActionsEntity

@Dao
interface FormAccessActionsDao: BaseDao<FormAccessActionsEntity> {
    @Query("SELECT * FROM FormAccessActionsEntity where id = :id")
    fun getById(id:String): FormAccessActionsEntity?

    @Query("SELECT :columnName FROM FormAccessActionsEntity where id = :id")
    fun getPropertyValue(columnName: String, id: String): Boolean?

}