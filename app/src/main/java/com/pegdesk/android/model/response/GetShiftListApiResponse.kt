package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.*
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class GetShiftListApiResponse : BaseApiResponse() {

    var getShiftList : ArrayList<ShiftListsData> = ArrayList()
    var total : Int?=null


    class GetShiftListDeserializer : JsonDeserializer<GetShiftListApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): GetShiftListApiResponse? {
            val ShiftListAPI = GetShiftListApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                ShiftListAPI.success = jsonObject.get("success").asBoolean
                if(ShiftListAPI.success==true){
                    if(jsonObject.get("data") is JsonArray){
                        val obj = jsonObject.get("data").asJsonArray
                        for(i in obj){
                            val ShiftListData : ShiftListsData = JsonUtils.parseJson<ShiftListsData>(i.toString())
                            ShiftListAPI.getShiftList.add(ShiftListData)
                        }
                    }
                }
            }
            if(jsonObject.has("total")){
                ShiftListAPI.total= jsonObject.get("total").asInt
            }
            else {
                if (jsonObject.has("code")) {
                    ShiftListAPI.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")){
                    ShiftListAPI.message = jsonObject.get("message").asString
                }
            }
            return ShiftListAPI
        }

    }
}