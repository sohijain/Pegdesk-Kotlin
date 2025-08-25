package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.Gson
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.model.response.TimeCardCorrectionData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import java.lang.reflect.Type

class UpdateTimeCardApiResponse : BaseApiResponse(){
    var updateTimeCardData : TimeCardCorrectionData?=null
    class UpdateTimeCardDeserializer : JsonDeserializer<UpdateTimeCardApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): UpdateTimeCardApiResponse {
            val TimeCardApi = UpdateTimeCardApiResponse()
            val jsonObject = json!!.asJsonObject
            if (jsonObject.has("success")){
                TimeCardApi.success = jsonObject.get("success").asBoolean
            }
            if (jsonObject.has("data")){
                val obj = jsonObject.get("data").asJsonObject
                TimeCardApi.updateTimeCardData = Gson().fromJson(obj, TimeCardCorrectionData::class.java)
            }
            if (jsonObject.has("code")){
                TimeCardApi.code = jsonObject.get("code").asString
            }
            if (jsonObject.has("message")){
                TimeCardApi.message = jsonObject.get("message").asString
            }
            return TimeCardApi
        }
    }
}