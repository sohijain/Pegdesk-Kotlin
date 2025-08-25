package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class QuizeFeedbackApiResponse : BaseApiResponse() {

    var getCurrentQuize : List<QuizeData>? = null

    class QuizeFeedbackDeserializer : JsonDeserializer<QuizeFeedbackApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): QuizeFeedbackApiResponse? {
            val quizeFeedbackApi = QuizeFeedbackApiResponse()
            val jsonObject = json?.asJsonObject

            if (jsonObject != null) {
                if (jsonObject.has("success")) {
                    quizeFeedbackApi.success = jsonObject.get("success").asBoolean
                }
                if (jsonObject.has("question")) {
                    val dataArray = jsonObject.getAsJsonArray("question")
                    quizeFeedbackApi.getCurrentQuize = dataArray.map {
                        Gson().fromJson(it, QuizeData::class.java)
                    }
                }

                if (jsonObject.has("code")) {
                    quizeFeedbackApi.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")) {
                    quizeFeedbackApi.message = jsonObject.get("message").asString
                }
            }

            return quizeFeedbackApi
        }
    }

}