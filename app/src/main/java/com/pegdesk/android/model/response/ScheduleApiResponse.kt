package com.pegdesk.android.repository.com.pegdesk.android.model.response
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse

class ScheduleApiResponse : BaseApiResponse() {
   /* var GetSchedule : GetAllScheduleData?=null


    class ScheduleDeserializer : JsonDeserializer<ScheduleApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): ScheduleApiResponse? {
            val ScheduleApi = ScheduleApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")) {
                ScheduleApi.success = jsonObject.get("success").asBoolean
                val gson = Gson().fromJson<GetAllScheduleData>(json, GetAllScheduleData::class.java)
                ScheduleApi.GetSchedule=gson

            }
            else {
                if (jsonObject.has("code")) {
                    ScheduleApi.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")){
                    ScheduleApi.message = jsonObject.get("message").asString
                }
            }
            return ScheduleApi
        }

    }*/
}