package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import java.lang.reflect.Type

class CHISurveyApiResponse : BaseApiResponse() {
    class CHISurveyApiDeserializer : JsonDeserializer<CHISurveyApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): CHISurveyApiResponse {
            val CHISurveyApi = CHISurveyApiResponse()
            val jsonObject = json!!.asJsonObject
            if (jsonObject.has("success")){
                CHISurveyApi.success = jsonObject.get("success").asBoolean
            }else{
                if (jsonObject.has("code")){
                    CHISurveyApi.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")){
                    CHISurveyApi.message = jsonObject.get("message").asString
                }
            }
            return CHISurveyApi
        }
    }
}