package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.*
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class GetAllSwapListApiResponse : BaseApiResponse() {

    var getAllSwap : ArrayList<AllSwapData> = ArrayList()
    var total : String?=null


    class AllSwapDeserializer : JsonDeserializer<GetAllSwapListApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): GetAllSwapListApiResponse? {
            val SwapShiftAPI = GetAllSwapListApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                SwapShiftAPI.success = jsonObject.get("success").asBoolean
                if(SwapShiftAPI.success==true){
                    if(jsonObject.get("data") is JsonArray){
                        val obj = jsonObject.get("data").asJsonArray
                        for(i in obj){
                            val SwapData : AllSwapData = JsonUtils.parseJson<AllSwapData>(i.toString())
                            SwapShiftAPI.getAllSwap.add(SwapData)
                        }
                    }
                }
            }
            if(jsonObject.has("total")){
                SwapShiftAPI.total= jsonObject.get("total").asString
            }
            else {
                if (jsonObject.has("code")) {
                    SwapShiftAPI.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")){
                    SwapShiftAPI.message = jsonObject.get("message").asString
                }
            }
            return SwapShiftAPI
        }

    }
}