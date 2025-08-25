package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.Gson
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import java.lang.reflect.Type

class MealBreakApiResponse : BaseApiResponse() {

    var mealBreakData : MealBreakData?=null

    class mealBreakDeserializer : JsonDeserializer<MealBreakApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): MealBreakApiResponse {
            val getResponse = MealBreakApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                getResponse.success = jsonObject.get("success").asBoolean
            }
            if(jsonObject.has("data")){
                val obj = jsonObject.get("data").asJsonObject
                getResponse.mealBreakData = Gson().fromJson(obj, MealBreakData::class.java)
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