package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.Gson
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import java.lang.reflect.Type

class UpdateShiftScheduleDetailsApiResponse : BaseApiResponse(){

    var updateshiftScheduleDetailsData : List<UpdateShiftScheduleDetailsData>? = null
    class updateshiftScheduleDetailsDeserializer : JsonDeserializer<UpdateShiftScheduleDetailsApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): UpdateShiftScheduleDetailsApiResponse {
            val shiftScheduleApi = UpdateShiftScheduleDetailsApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                shiftScheduleApi.success= jsonObject.get("success").asBoolean
            }
            if(jsonObject.has("data")){
                val obj = jsonObject.get("data").asJsonObject
                shiftScheduleApi.updateshiftScheduleDetailsData =
                    listOf(Gson().fromJson(obj, UpdateShiftScheduleDetailsData::class.java))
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