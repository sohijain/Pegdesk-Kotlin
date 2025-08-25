package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.Gson
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import java.lang.reflect.Type

class GetShiftScheduleDetailsApiResponse : BaseApiResponse(){

    var shiftScheduleDetailsData : List<ShiftScheduleDetailsData>? = null
    class GetshiftScheduleDetailsDeserializer : JsonDeserializer<GetShiftScheduleDetailsApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): GetShiftScheduleDetailsApiResponse {
            val shiftScheduleApi = GetShiftScheduleDetailsApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                shiftScheduleApi.success= jsonObject.get("success").asBoolean
            }
            if(jsonObject.has("data")){
                val obj = jsonObject.get("data").asJsonObject
                shiftScheduleApi.shiftScheduleDetailsData =
                    listOf(Gson().fromJson(obj, ShiftScheduleDetailsData::class.java))
            }
            if(jsonObject.has("code")){
                shiftScheduleApi.code=jsonObject.get("code").asString
            }
            if(jsonObject.has("message")){
                shiftScheduleApi.message= jsonObject.get("message").asString
            }
            return shiftScheduleApi
        }
    }
}