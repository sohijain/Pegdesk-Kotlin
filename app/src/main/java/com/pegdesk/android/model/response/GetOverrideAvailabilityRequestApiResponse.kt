package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.*
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class GetOverrideAvailabilityRequestApiResponse : BaseApiResponse() {

    var OverrideAvailability : ArrayList<OverrideAvailabilityRequestData> = ArrayList()
    var total : String?=null


    class OverrideAvailabilityRequestDeserializer : JsonDeserializer<GetOverrideAvailabilityRequestApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): GetOverrideAvailabilityRequestApiResponse? {
            val OverrideAvailabilityAPI = GetOverrideAvailabilityRequestApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                OverrideAvailabilityAPI.success = jsonObject.get("success").asBoolean
                if(OverrideAvailabilityAPI.success==true){
                    if(jsonObject.get("data") is JsonArray){
                        val obj = jsonObject.get("data").asJsonArray
                        for(i in obj){
                            val OverrideData : OverrideAvailabilityRequestData = JsonUtils.parseJson<OverrideAvailabilityRequestData>(i.toString())
                            OverrideAvailabilityAPI.OverrideAvailability.add(OverrideData)
                        }
                    }
                }
            }
            if(jsonObject.has("total")){
                OverrideAvailabilityAPI.total= jsonObject.get("total").asString
            }
            else {
                if (jsonObject.has("code")) {
                    OverrideAvailabilityAPI.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")){
                    OverrideAvailabilityAPI.message = jsonObject.get("message").asString
                }
            }
            return OverrideAvailabilityAPI
        }

    }
}