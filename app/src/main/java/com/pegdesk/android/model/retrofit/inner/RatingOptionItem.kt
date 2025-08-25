package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.database.entities.RatingOptionsAttributeEntity


data class RatingOptionItem(

    @field:SerializedName("id")
    val id: String? = null,

    @field:SerializedName("default")
    val jsonMemberDefault: Boolean? = null,

    @field:SerializedName("active_status")
    val activeStatus: String? = null,

    @field:SerializedName("updated_at")
    val updatedAt: String? = null,

    @field:SerializedName("choice_name")
    val choiceName: String? = null,

    @field:SerializedName("name")
    val name: String? = null,

    @field:SerializedName("created_at")
    val createdAt: String? = null,

    @field:SerializedName("choice")
    val choice: String? = null,

    @field:SerializedName("value")
    val value: Int? = null,

    @field:SerializedName("rating_type_id")
    val ratingTypeId: String? = null,

    @field:SerializedName("color_code")
    val colorCode: String? = null,

    @field:SerializedName("deficient")
    val deficient: Boolean? = null
) {
    fun toEntity(): RatingOptionsAttributeEntity {
        return RatingOptionsAttributeEntity(
            id?:"", ratingTypeId?:"", jsonMemberDefault,
            activeStatus,
            updatedAt,
            choiceName,
            name,
            createdAt,
            choice,
            value,
            colorCode,
            deficient
        )
    }

    override fun equals(other: Any?): Boolean {
        if (other is RatingOptionItem) {
            return other.id?.equals(id) ?: false
        } else
            return super.equals(other)
    }
}

fun RatingOptionsAttributeEntity.fromEntity() : RatingOptionItem{
    return RatingOptionItem(id,is_default,active_status,updated_at,choice_name,name,created_at,choice,value, rating_type_id,color_code,deficient)
}
