package com.app.immortal.models

import android.util.Log
import com.google.gson.JsonArray
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.model.response.NotificationData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class NotificationApiResponse : BaseApiResponse() {
    var notificationList : ArrayList<NotificationData> = ArrayList()
    var total : Int?=null


    class NotificationDeserializer : JsonDeserializer<NotificationApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): NotificationApiResponse? {
            val notificationApi = NotificationApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                notificationApi.success = jsonObject.get("success").asBoolean

                if(notificationApi.success==true){
                    if(jsonObject.get("data") is JsonArray){
                        val obj = jsonObject.get("data").asJsonArray
                        for(i in obj){
                            val upCommingData : NotificationData = JsonUtils.parseJson<NotificationData>(i.toString())
                            notificationApi.notificationList.add(upCommingData)
                        }
                    }
                }
            }
            if(jsonObject.has("total")){
                notificationApi.total= jsonObject.get("total").asInt
            }
            else {
                if (jsonObject.has("code")) {
                    notificationApi.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")){
                    notificationApi.message = jsonObject.get("message").asString
                }
            }
            return notificationApi
        }

    }
}