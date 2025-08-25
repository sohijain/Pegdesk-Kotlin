package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.Gson
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import java.lang.reflect.Type

class GetAvailabilityApiResponse : BaseApiResponse(){

    var availabilityData : GetAvailabilityData?=null
    class GetAvailabilityDeserializer : JsonDeserializer<GetAvailabilityApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): GetAvailabilityApiResponse {
            val availabilityApi = GetAvailabilityApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                availabilityApi.success= jsonObject.get("success").asBoolean
            }
            if(jsonObject.has("data")){
                val obj = jsonObject.get("data").asJsonObject
                availabilityApi.availabilityData = Gson().fromJson(obj, GetAvailabilityData::class.java)
            }
            if(jsonObject.has("code")){
                availabilityApi.code=jsonObject.get("code").asString
            }
            if(jsonObject.has("message")){
                availabilityApi.message= jsonObject.get("message").asString
            }
            return availabilityApi
        }
    }
}