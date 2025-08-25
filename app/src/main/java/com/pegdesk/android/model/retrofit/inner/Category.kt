package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.database.entities.CategoryEntity

data class 	Category(

	@field:SerializedName("id")
	val id: String? = null,

	@field:SerializedName("active_status")
	val activeStatus: String? = null,

	@field:SerializedName("updated_at")
	val updatedAt: String? = null,

	@field:SerializedName("name")
	var name: String? = null,

	@field:SerializedName("created_at")
	val createdAt: String? = null,

) {
	fun toEntity() : CategoryEntity{
		return CategoryEntity(id!!,activeStatus,updatedAt,name,createdAt)
	}
}

fun CategoryEntity.fromEntity() :Category{
	val category = Category(id,active_status,updated_at,name,created_at)
	return category
}