package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.database.entities.RatingTypeEntity
import com.pegdesk.android.database.entities.combined.RatingTypeWithAttributes

data class RatingTypeItem(

    @field:SerializedName("id")
    val id: String? = null,

    @field:SerializedName("name")
    val name: String? = null,

    @field:SerializedName("prefix")
    val prefix: String? = null,

    @field:SerializedName("suffix")
    val suffix: String? = null,

    @field:SerializedName("choice")
    val choice: String? = null,

    @field:SerializedName("inspector_choice")
    val inspectorChoice: Int? = null,

    @field:SerializedName("category")
    val category: String? = null,


    @field:SerializedName("created_at")
    val createdAt: String? = null,

    @field:SerializedName("updated_at")
    val updatedAt: String? = null,

    @field:SerializedName("active_status")
    val activeStatus: String? = null,

    @field:SerializedName("rating_options_attributes")
    val ratingOptionsAttributes: List<RatingOptionItem>? = null
) {
    fun toEntity(): RatingTypeEntity {
        return RatingTypeEntity(id!!, name, prefix,suffix,choice,inspectorChoice,category,createdAt,updatedAt,activeStatus)
    }
}

fun RatingTypeEntity.fromEntity():RatingTypeItem{
    return RatingTypeItem(id,name,prefix,suffix,choice,inspectorChoice,category,created_at,updated_at,active_status,ratingOptionsAttributes = null)
}

fun RatingTypeWithAttributes.fromEntity():RatingTypeItem{
    return RatingTypeItem(ratingType.id,ratingType.name,ratingType.prefix,ratingType.suffix,ratingType.choice,ratingType.inspectorChoice,ratingType.category,ratingType.created_at,ratingType.updated_at,ratingType.active_status,ratingOptionsAttributes?.map { it.fromEntity() })
}