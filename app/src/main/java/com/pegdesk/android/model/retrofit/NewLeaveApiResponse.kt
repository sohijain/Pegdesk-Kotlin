package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.JsonArray
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllNewLeaves
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class NewLeaveApiResponse : BaseApiResponse() {
    
var newLeaveList : ArrayList<AllNewLeaves> = ArrayList()
    var total : Int?=null


    class NewLeaveDeserializer : JsonDeserializer<NewLeaveApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): NewLeaveApiResponse? {
            val NewLeaveAPI = NewLeaveApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                NewLeaveAPI.success = jsonObject.get("success").asBoolean
                if(NewLeaveAPI.success==true){
                    if(jsonObject.get("data") is JsonArray){
                        val obj = jsonObject.get("data").asJsonArray
                        for(i in obj){
                            val upCommingData : AllNewLeaves = JsonUtils.parseJson<AllNewLeaves>(i.toString())
                            NewLeaveAPI.newLeaveList.add(upCommingData)
                        }
                    }
                }
            }
            if(jsonObject.has("total")){
               NewLeaveAPI.total= jsonObject.get("total").asInt
            }
            else {
                if (jsonObject.has("code")) {
                    NewLeaveAPI.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")){
                    NewLeaveAPI.message = jsonObject.get("message").asString
                }
            }
            return NewLeaveAPI
        }

    }
}