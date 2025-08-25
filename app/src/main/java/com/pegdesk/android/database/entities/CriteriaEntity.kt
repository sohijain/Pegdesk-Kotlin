package com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class CriteriaEntity(
    @PrimaryKey
    var id  : Int?  = null,
    var name : String?  = null,
    var activeStatus : String?  = null,
    var hide : Boolean? = null

)
