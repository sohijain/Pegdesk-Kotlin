package com.app.immortal.models

import com.google.gson.JsonArray
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.model.response.FrontlineUserLists
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class GetFrontlineUserApiResponse : BaseApiResponse() {

    var frontlineUserList : ArrayList<FrontlineUserLists> = ArrayList()

    class GetFrontlineUserDeserializer : JsonDeserializer<GetFrontlineUserApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): GetFrontlineUserApiResponse? {
            val FrontlineUserApi = GetFrontlineUserApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                FrontlineUserApi.success = jsonObject.get("success").asBoolean

                if(FrontlineUserApi.success==true){
                    if(jsonObject.get("data") is JsonArray){
                        val obj = jsonObject.get("data").asJsonArray
                        for(i in obj){
                            val FrontlineUserData : FrontlineUserLists = JsonUtils.parseJson<FrontlineUserLists>(i.toString())
                            FrontlineUserApi.frontlineUserList.add(FrontlineUserData)
                        }
                    }
                }
            }
            else {
                if (jsonObject.has("code")) {
                    FrontlineUserApi.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")){
                    FrontlineUserApi.message = jsonObject.get("message").asString
                }
            }
            return FrontlineUserApi
        }

    }
}