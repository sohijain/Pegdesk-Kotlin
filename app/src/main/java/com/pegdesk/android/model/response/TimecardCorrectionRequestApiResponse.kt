package com.app.immortal.models

import com.google.gson.JsonArray
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.model.response.TimeCardCorrectionsLists
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class TimecardCorrectionRequestApiResponse : BaseApiResponse() {

    var timecardCorrectionRequestList : ArrayList<TimeCardCorrectionsLists> = ArrayList()

    var total : String?=null

    class GetTimeCardCorrectionsDeserializer : JsonDeserializer<TimecardCorrectionRequestApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): TimecardCorrectionRequestApiResponse? {
            val PayrollTimeCardCorrections = TimecardCorrectionRequestApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                PayrollTimeCardCorrections.success = jsonObject.get("success").asBoolean

                if(PayrollTimeCardCorrections.success==true){
                    if(jsonObject.get("data") is JsonArray){
                        val obj = jsonObject.get("data").asJsonArray
                        for(i in obj){
                            val PayrollFrontlineUserData : TimeCardCorrectionsLists = JsonUtils.parseJson<TimeCardCorrectionsLists>(i.toString())
                            PayrollTimeCardCorrections.timecardCorrectionRequestList.add(PayrollFrontlineUserData)
                        }
                    }
                }
            }
            if(jsonObject.has("total")){
                PayrollTimeCardCorrections.total= jsonObject.get("total").asString
            }
            return PayrollTimeCardCorrections
        }

    }
}