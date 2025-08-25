package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.JsonArray
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class GetCleaningWorkerListResponse  : BaseApiResponse() {

    var getCompanyList : ArrayList<CleaningWorkerData> = ArrayList()
    var total : Int?=null


    class JobListDeserializer : JsonDeserializer<GetCleaningWorkerListResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): GetCleaningWorkerListResponse? {
            val ShiftAPI = GetCleaningWorkerListResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                ShiftAPI.success = jsonObject.get("success").asBoolean
                if(ShiftAPI.success==true){
                    if(jsonObject.get("data") is JsonArray){
                        val obj = jsonObject.get("data").asJsonArray
                        for(i in obj){
                            val JobData : CleaningWorkerData = JsonUtils.parseJson<CleaningWorkerData>(i.toString())
                            ShiftAPI.getCompanyList.add(JobData)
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