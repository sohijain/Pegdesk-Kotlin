package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.Gson
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import java.lang.reflect.Type

class ClockOutApiResponse : BaseApiResponse() {

    var clockOutData : ClockOutData?=null

    class ClockOutDeserializer : JsonDeserializer<ClockOutApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): ClockOutApiResponse {
            val getResponse = ClockOutApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                getResponse.success = jsonObject.get("success").asBoolean
            }
            if(jsonObject.has("data")){
                val obj = jsonObject.get("data").asJsonObject
                getResponse.clockOutData = Gson().fromJson(obj, ClockOutData::class.java)
            }
            if(jsonObject.has("code")){
                getResponse.code = jsonObject.get("code").asString
            }
            if(jsonObject.has("message")){
                getResponse.message = jsonObject.get("message").asString
            }
            return getResponse
        }

    }
}