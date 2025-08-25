package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import java.lang.reflect.Type

class DeleteShiftApiResponse : BaseApiResponse() {
    class DeleteShiftApiDeserializer : JsonDeserializer<DeleteShiftApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): DeleteShiftApiResponse {
            val deleteShiftApi = DeleteShiftApiResponse()
            val jsonObject = json!!.asJsonObject
            if (jsonObject.has("success")){
                deleteShiftApi.success = jsonObject.get("success").asBoolean
            }else{
                if (jsonObject.has("code")){
                    deleteShiftApi.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")){
                    deleteShiftApi.message = jsonObject.get("message").asString
                }
            }
            return deleteShiftApi
        }

    }
}