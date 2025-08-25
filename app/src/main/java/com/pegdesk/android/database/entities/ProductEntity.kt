package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class ProductEntity(
    @PrimaryKey
    val id:Int,
    val name:String,
    val type :String,
    val os1 :Boolean,
    )


