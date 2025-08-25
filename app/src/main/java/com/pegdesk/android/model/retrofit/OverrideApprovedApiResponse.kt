package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.JsonArray
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetOverrideAvailabilityRequestApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.OverrideAvailabilityRequestData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class OverrideApprovedApiResponse : BaseApiResponse() {

    var AvailabilityApproved : ArrayList<OverrideAvailabilityRequestData> = ArrayList()

    class OverrideApprovedAvailabilityDeserializer : JsonDeserializer<OverrideApprovedApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): OverrideApprovedApiResponse? {
            val OverrideAvailabilityAPI = OverrideApprovedApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                OverrideAvailabilityAPI.success = jsonObject.get("success").asBoolean
                if(OverrideAvailabilityAPI.success==true){
                    if(jsonObject.get("data") is JsonArray){
                        val obj = jsonObject.get("data").asJsonArray
                        for(i in obj){
                            val OverrideData : OverrideAvailabilityRequestData = JsonUtils.parseJson<OverrideAvailabilityRequestData>(i.toString())
                            OverrideAvailabilityAPI.AvailabilityApproved.add(OverrideData)
                        }
                    }
                }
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