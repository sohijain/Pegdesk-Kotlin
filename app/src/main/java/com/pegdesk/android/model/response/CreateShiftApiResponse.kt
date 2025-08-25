package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.Gson
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import java.lang.reflect.Type

class CreateShiftApiResponse : BaseApiResponse(){
    var createShiftData : CreateShiftData?=null
    class CreateShiftDeserializer : JsonDeserializer<CreateShiftApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): CreateShiftApiResponse {
            val Shift = CreateShiftApiResponse()
            val jsonObject = json!!.asJsonObject
            if (jsonObject.has("success")){
                Shift.success = jsonObject.get("success").asBoolean
            }
            if (jsonObject.has("data")){
                val obj = jsonObject.get("data").asJsonObject
                Shift.createShiftData = Gson().fromJson(obj,CreateShiftData::class.java)
            }
            if (jsonObject.has("code")){
                Shift.code = jsonObject.get("code").asString
            }
            if (jsonObject.has("message")){
                Shift.message = jsonObject.get("message").asString
            }
            return Shift
        }
    }
}
