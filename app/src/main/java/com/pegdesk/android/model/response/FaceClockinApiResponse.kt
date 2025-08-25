package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import java.lang.reflect.Type

class FaceClockinApiResponse : BaseApiResponse() {

    var FaceclockInData: JsonObject? = null

    class FaceClockINDeserializer : JsonDeserializer<FaceClockinApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): FaceClockinApiResponse? {
            // Check if json is null
            if (json == null || json.isJsonNull) {
                return null
            }

            val FaceclockINApi = FaceClockinApiResponse()
            val jsonObject = json.asJsonObject

            if (jsonObject.has("success")) {
                FaceclockINApi.success = jsonObject.get("success").asBoolean

                if (FaceclockINApi.success == true) {
                    FaceclockINApi.FaceclockInData = json.asJsonObject
                } else {
                    if (jsonObject.has("message")) {
                        FaceclockINApi.message = jsonObject.get("message").asString
                    }
                }
            } else {
                if (jsonObject.has("code")) {
                    FaceclockINApi.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")) {
                    FaceclockINApi.message = jsonObject.get("message").asString
                }
            }
            return FaceclockINApi
        }
    }
}
