package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.*
import com.pegdesk.android.model.response.AllLeaveData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import java.lang.reflect.Type

class GetAllLeaveApiResponse : BaseApiResponse() {

    var GetAllLeave : AllLeaveData?=null

    class AllLeaveDeserializer : JsonDeserializer<GetAllLeaveApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): GetAllLeaveApiResponse? {
            val LeaveApi = GetAllLeaveApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")) {
                LeaveApi.success = jsonObject.get("success").asBoolean
                val gson = Gson().fromJson<AllLeaveData>(json, AllLeaveData::class.java)
                LeaveApi.GetAllLeave=gson

            }
            else {
                if (jsonObject.has("code")) {
                    LeaveApi.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")){
                    LeaveApi.message = jsonObject.get("message").asString
                }
            }
            return LeaveApi
        }

    }
}