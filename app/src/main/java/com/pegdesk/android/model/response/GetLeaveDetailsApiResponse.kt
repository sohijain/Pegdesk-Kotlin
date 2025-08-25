package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.*
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import java.lang.reflect.Type

class GetLeaveDetailsApiResponse : BaseApiResponse() {

    var GetLeaveDetails : LeaveDetailsData?=null

    class LeaveDetailsDeserializer : JsonDeserializer<GetLeaveDetailsApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): GetLeaveDetailsApiResponse? {
            val LeaveApi = GetLeaveDetailsApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")) {
                LeaveApi.success = jsonObject.get("success").asBoolean
                val gson = Gson().fromJson<LeaveDetailsData>(json, LeaveDetailsData::class.java)
                LeaveApi.GetLeaveDetails = gson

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