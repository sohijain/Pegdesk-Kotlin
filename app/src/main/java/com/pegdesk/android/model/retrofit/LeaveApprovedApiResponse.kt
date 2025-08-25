package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import java.lang.reflect.Type

class LeaveApprovedApiResponse : BaseApiResponse() {
    class LeaveApprovedDeserializer : JsonDeserializer<LeaveApprovedApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): LeaveApprovedApiResponse {
            val LeaveApi = LeaveApprovedApiResponse()
            val jsonObject = json!!.asJsonObject
            if (jsonObject.has("success")) {
                LeaveApi.success = jsonObject.get("success").asBoolean
            }else{
                if (jsonObject.has("code")){
                    LeaveApi.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")){
                    LeaveApi.message = jsonObject.get("message").asString
                }
            }
            return LeaveApi
        }

    }
}