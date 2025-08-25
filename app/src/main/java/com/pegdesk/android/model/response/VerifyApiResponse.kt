package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import java.lang.reflect.Type

class VerifyApiResponse : BaseApiResponse() {
    var successs: Boolean = false
    var messages: String? = null

    class VerifyApiDeserializer : JsonDeserializer<VerifyApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): VerifyApiResponse {
            val CHISurveyApi = VerifyApiResponse()
            val jsonObject = json!!.asJsonObject

            if (jsonObject.has("success")) {
                CHISurveyApi.successs = jsonObject.get("success").asBoolean
            }
            if (jsonObject.has("message")) {
                CHISurveyApi.messages = jsonObject.get("message").asString
            }

            return CHISurveyApi
        }
    }
}
