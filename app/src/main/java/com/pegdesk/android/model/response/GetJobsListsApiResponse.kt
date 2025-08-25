package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.*
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class GetJobsListsApiResponse : BaseApiResponse() {

    var getJobsList : ArrayList<JobsData> = ArrayList()
    var total : Int?=null


    class JobListDeserializer : JsonDeserializer<GetJobsListsApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): GetJobsListsApiResponse? {
            val ShiftAPI = GetJobsListsApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                ShiftAPI.success = jsonObject.get("success").asBoolean
                if(ShiftAPI.success==true){
                    if(jsonObject.get("data") is JsonArray){
                        val obj = jsonObject.get("data").asJsonArray
                        for(i in obj){
                            val JobData : JobsData = JsonUtils.parseJson<JobsData>(i.toString())
                            ShiftAPI.getJobsList.add(JobData)
                        }
                    }
                }
            }
            if(jsonObject.has("total")){
                ShiftAPI.total= jsonObject.get("total").asInt
            }
            else {
                if (jsonObject.has("code")) {
                    ShiftAPI.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")){
                    ShiftAPI.message = jsonObject.get("message").asString
                }
            }
            return ShiftAPI
        }

    }
}