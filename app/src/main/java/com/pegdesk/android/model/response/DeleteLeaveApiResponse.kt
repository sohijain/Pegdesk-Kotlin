package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import java.lang.reflect.Type

class DeleteLeaveApiResponse : BaseApiResponse() {
    class DeleteApiDeserializer : JsonDeserializer<DeleteLeaveApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): DeleteLeaveApiResponse {
            val deleteleaveApi = DeleteLeaveApiResponse()
            val jsonObject = json!!.asJsonObject
            if (jsonObject.has("success")){
                deleteleaveApi.success = jsonObject.get("success").asBoolean
            }else{
                if (jsonObject.has("code")){
                    deleteleaveApi.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")){
                    deleteleaveApi.message = jsonObject.get("message").asString
                }
            }
            return deleteleaveApi
        }

    }
}