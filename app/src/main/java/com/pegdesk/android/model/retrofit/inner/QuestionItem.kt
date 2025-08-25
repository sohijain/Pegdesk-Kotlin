package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.database.dao.QuestionDao
import com.pegdesk.android.database.entities.AnswerEntity
import com.pegdesk.android.database.entities.QuestionEntity

data class Question(


	@field:SerializedName("id")
	val id: String = PegDeskApp.getLocalID(),

	@field:SerializedName("title")
	val title: String? = null,

	@field:SerializedName("about")
	val about: String? = null,

	@field:SerializedName("category")
	val category: String? = null,

	@field:SerializedName("created_at")
	val createdAt: String? = null,

	@field:SerializedName("updated_at")
	val updatedAt: String? = null,


){
	fun toEntity(): QuestionEntity{
		return QuestionEntity(id,title,about,category,createdAt,updatedAt)
	}
}

fun QuestionEntity.fromEntity():Question{
	return Question(id,title,about,category,created_at,updated_at)
}