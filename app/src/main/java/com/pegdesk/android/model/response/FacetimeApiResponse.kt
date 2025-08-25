package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import java.lang.reflect.Type

class FacetimeApiResponse : BaseApiResponse() {

    var isValid: Boolean? = null

    class FacetimeApiDeserializer : JsonDeserializer<FacetimeApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): FacetimeApiResponse {
            val faceTimeApi = FacetimeApiResponse()
            val jsonObject = json!!.asJsonObject

            if (jsonObject.has("success")) {
                faceTimeApi.success = jsonObject.get("success").asBoolean
            }

            if (jsonObject.has("isValid")) {
                faceTimeApi.isValid = jsonObject.get("isValid").asBoolean
            } else {
                if (jsonObject.has("code")) {
                    faceTimeApi.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")) {
                    faceTimeApi.message = jsonObject.get("message").asString
                }
            }

            return faceTimeApi
        }
    }
}