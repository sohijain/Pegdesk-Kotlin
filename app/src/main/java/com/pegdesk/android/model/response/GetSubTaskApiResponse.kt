package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.bitcot.temocare.client.models.gson.SubTaskTicketsData
import com.google.gson.*
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import java.lang.reflect.Type

class GetSubTaskApiResponse : BaseApiResponse() {

    var GetSubTaskTickets : SubTaskTicketsData?=null

    class SubTaskDeserializer : JsonDeserializer<GetSubTaskApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): GetSubTaskApiResponse? {
            val TaskApi = GetSubTaskApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")) {
                TaskApi.success = jsonObject.get("success").asBoolean
                val gson = Gson().fromJson<SubTaskTicketsData>(json, SubTaskTicketsData::class.java)
                TaskApi.GetSubTaskTickets=gson

            }
            else {
                if (jsonObject.has("code")) {
                    TaskApi.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")){
                    TaskApi.message = jsonObject.get("message").asString
                }
            }
            return TaskApi
        }

    }
}