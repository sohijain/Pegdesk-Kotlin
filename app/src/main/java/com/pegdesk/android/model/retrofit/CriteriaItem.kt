package com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.database.entities.CriteriaEntity

data class CriteriaItem(
    @SerializedName("id" )
    var id  : Int?  = null,
    @SerializedName("name")
    var name : String?  = null,
    @SerializedName("active_status" )
    var activeStatus : String?  = null,
    @SerializedName("hide")
    var hide : Boolean? = null
)

{
    fun toEntity() : CriteriaEntity {
        return CriteriaEntity(id!!,name,activeStatus,hide)
    }

    fun CriteriaEntity.fromEntity() : CriteriaItem {
        val criteria =CriteriaItem(id!!,name,activeStatus,hide)
        return criteria
    }
}
