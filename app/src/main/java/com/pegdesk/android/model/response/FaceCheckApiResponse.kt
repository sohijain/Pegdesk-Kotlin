package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.Gson
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.pegdesk.android.model.pojo.FaceRecognitionLoginModel
import com.pegdesk.android.model.response.LoginModel
import com.pegdesk.android.model.response.User
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.TAG
import java.lang.reflect.Type


class FaceCheckApiResponse  {

    var userModel: FaceRecognitionLoginModel? = null


    //    var faceCheckList : FaceCheckData?=null
    var faceCheckList: JsonObject? = null

    class FaceCheckDeserializer : JsonDeserializer<FaceCheckApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): FaceCheckApiResponse? {
            val facecheckApi = FaceCheckApiResponse()
            val jsonObject = json!!.asJsonObject
            facecheckApi.userModel =
                Gson().fromJson(jsonObject, FaceRecognitionLoginModel::class.java)
            /* if(jsonObject.has("success")){
                facecheckApi.success = jsonObject.get("success").asBoolean
            }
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
            return facecheckApi
        }*/
            return facecheckApi


        }
    }
}