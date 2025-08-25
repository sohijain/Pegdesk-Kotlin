package com.pegdesk.android.repository.com.pegdesk.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.pegdesk.android.database.dao.BaseDao
import com.pegdesk.android.model.response.Product
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.ProductEntity

@Dao
interface ProductDao :BaseDao<ProductEntity> {

    @Query("SELECT * FROM ProductEntity")
    fun getAll():List<ProductEntity>

}