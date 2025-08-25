package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import java.lang.reflect.Type

class ShiftApprovedApiResponse : BaseApiResponse() {
    class ShiftApprovedDeserializer : JsonDeserializer<ShiftApprovedApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): ShiftApprovedApiResponse {
            val ShiftApi = ShiftApprovedApiResponse()
            val jsonObject = json!!.asJsonObject
            if (jsonObject.has("success")) {
                ShiftApi.success = jsonObject.get("success").asBoolean
            }else{
                if (jsonObject.has("code")){
                    ShiftApi.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")){
                    ShiftApi.message = jsonObject.get("message").asString
                }
            }
            return ShiftApi
        }

    }
}