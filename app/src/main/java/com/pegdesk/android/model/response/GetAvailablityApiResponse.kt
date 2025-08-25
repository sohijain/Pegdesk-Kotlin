package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.*
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class GetAvailablityApiResponse : BaseApiResponse() {

    var getAvailablity : ArrayList<AvailablityData> = ArrayList()
    var total : Int?=null


    class AvailablityDeserializer : JsonDeserializer<GetAvailablityApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): GetAvailablityApiResponse? {
            val ShiftAPI = GetAvailablityApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                ShiftAPI.success = jsonObject.get("success").asBoolean
                if(ShiftAPI.success==true){
                    if(jsonObject.get("data") is JsonArray){
                        val obj = jsonObject.get("data").asJsonArray
                        for(i in obj){
                            val ShiftData : AvailablityData = JsonUtils.parseJson<AvailablityData>(i.toString())
                            ShiftAPI.getAvailablity.add(ShiftData)
                        }
                    }
                }
            }
            if(jsonObject.has("total")){
                ShiftAPI.total= jsonObject.get("total").asInt
            }
            else {
                if (jsonObject.has("code")) {
                    ShiftAPI.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")){
                    ShiftAPI.message = jsonObject.get("message").asString
                }
            }
            return ShiftAPI
        }

    }
}