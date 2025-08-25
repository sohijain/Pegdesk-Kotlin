package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.database.entities.AnswerEntity
import com.pegdesk.android.database.entities.FeedbackEntity
import com.pegdesk.android.database.entities.combined.AnswerWithQuestion
import org.json.JSONArray
import org.json.JSONObject

data class AnswerItem(


	@field:SerializedName("id")
	val id: String = PegDeskApp.getLocalID(),

	@field:SerializedName("feedback_id")
	var feedbackId: String? = null,

	@field:SerializedName("quiz_id")
	val quizId: String? = null,

	@field:SerializedName("answer")
	var answer: String? = null,

	@field:SerializedName("updated_at")
	val updatedAt: String? = null,

	@field:SerializedName("created_at")
	val createdAt: String? = null,

	@field:SerializedName("question")
	val question: Question? = null,

){
	fun toEntity(): AnswerEntity {
		return AnswerEntity(id,feedbackId,quizId,answer,updatedAt,createdAt)
	}
}
fun List<AnswerItem>.toRequestJSON():JSONArray{
	val jsonArray = JSONArray()
	this.forEach {
		val jsonObject = JSONObject()
		jsonObject.put("quiz_id",it.quizId)
		jsonObject.put("answer",it.answer)
		jsonArray.put(jsonObject)
	}
	return jsonArray
}

fun AnswerWithQuestion.fromEntity():AnswerItem{
	return AnswerItem(answer.id,answer.feedback_id,answer.quiz_id,answer.answer,answer.updated_at,answer.created_at,question?.fromEntity())
}