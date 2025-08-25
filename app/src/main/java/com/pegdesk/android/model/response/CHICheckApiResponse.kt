package com.app.immortal.models

import com.google.gson.*
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CHICheckData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class CHICheckApiResponse : BaseApiResponse() {
    var CHICheckList : CHICheckData?=null
    var chi_survey : Boolean?=null


    class CHICheckDeserializer : JsonDeserializer<CHICheckApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): CHICheckApiResponse? {
            val chicheckApi = CHICheckApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                chicheckApi.success = jsonObject.get("success").asBoolean
            }
            if(jsonObject.has("chi_survey")){
                chicheckApi.chi_survey= jsonObject.get("chi_survey").asBoolean

                if (chicheckApi.chi_survey == true) {
                    if (jsonObject.get("chiSurvey") is JsonObject) {
                        val obj = jsonObject.get("chiSurvey").asJsonObject

                        chicheckApi.CHICheckList = Gson().fromJson(obj, CHICheckData::class.java)
                    }
                }

            }
            else {
                if (jsonObject.has("code")) {
                    chicheckApi.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")){
                    chicheckApi.message = jsonObject.get("message").asString
                }
            }
            return chicheckApi
        }

    }
}