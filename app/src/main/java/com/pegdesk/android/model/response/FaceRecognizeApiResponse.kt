package com.app.immortal.models

import com.google.gson.*
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import java.lang.reflect.Type

class FaceRecognizeApiResponse : BaseApiResponse() {

    var faceCheckList : JsonObject?=null

    class FaceCheckDeserializer : JsonDeserializer<FaceRecognizeApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): FaceRecognizeApiResponse? {
            val facecheckApi = FaceRecognizeApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                facecheckApi.success = jsonObject.get("success").asBoolean

                if (facecheckApi.success == true) {
                    if (jsonObject.get("user") is JsonObject) {
                        val obj = jsonObject.get("user").asJsonObject
                        val innerObj = obj.get("user").asJsonObject

                        facecheckApi.faceCheckList = jsonObject
                    }
                }
                else {
                    if (jsonObject.has("code")) {
                        facecheckApi.code = jsonObject.get("code").asString
                    }
                    if (jsonObject.has("message")){
                        facecheckApi.message = jsonObject.get("message").asString
                    }
                }
            }

            return facecheckApi
        }

    }
}