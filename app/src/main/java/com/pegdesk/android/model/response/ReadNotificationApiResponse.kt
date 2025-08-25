package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.*
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import java.lang.reflect.Type

class ReadNotificationApiResponse : BaseApiResponse(){
    var notificationList : NotificationData?=null
    var total : Int?=null


    class ReadNotificationDeserializer : JsonDeserializer<ReadNotificationApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): ReadNotificationApiResponse? {
            val notificationApi = ReadNotificationApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                notificationApi.success = jsonObject.get("success").asBoolean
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


