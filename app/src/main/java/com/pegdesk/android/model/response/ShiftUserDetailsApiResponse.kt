package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.Gson
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import java.lang.reflect.Type

class ShiftUserDetailsApiResponse : BaseApiResponse() {

    var userDetailData : PayrollFrontlineUserLists?=null

    class ShiftUserDeserializer : JsonDeserializer<ShiftUserDetailsApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): ShiftUserDetailsApiResponse {
            val getResponse = ShiftUserDetailsApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                getResponse.success = jsonObject.get("success").asBoolean
            }
            if(jsonObject.has("user")){
                val obj = jsonObject.get("user").asJsonObject
                getResponse.userDetailData = Gson().fromJson(obj, PayrollFrontlineUserLists::class.java)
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