package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.JsonArray
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class GetShiftListBasedOnIDApiResponse : BaseApiResponse() {

    var getShiftListId : ArrayList<getShiftListIdData> = ArrayList()
    var total : Int?=null


    class getShiftListIdDeserializer : JsonDeserializer<GetShiftListBasedOnIDApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): GetShiftListBasedOnIDApiResponse? {
            val ShiftListIdAPI = GetShiftListBasedOnIDApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                ShiftListIdAPI.success = jsonObject.get("success").asBoolean
                if(ShiftListIdAPI.success==true){
                    if(jsonObject.get("data") is JsonArray){
                        val obj = jsonObject.get("data").asJsonArray
                        for(i in obj){
                            val shiftListId : getShiftListIdData = JsonUtils.parseJson<getShiftListIdData>(i.toString())
                            ShiftListIdAPI.getShiftListId.add(shiftListId)
                        }
                    }
                }
            }
            if(jsonObject.has("total")){
                ShiftListIdAPI.total= jsonObject.get("total").asInt
            }
            else {
                if (jsonObject.has("code")) {
                    ShiftListIdAPI.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")){
                    ShiftListIdAPI.message = jsonObject.get("message").asString
                }
            }
            return ShiftListIdAPI
        }

    }
}