package com.app.immortal.models

import com.google.gson.JsonArray
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.model.response.RateListsData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.TimeSheetLists
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class RateListsApiResponse : BaseApiResponse() {

    var rateLists : ArrayList<RateListsData> = ArrayList()

    class RateListsDeserializer : JsonDeserializer<RateListsApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): RateListsApiResponse? {
            val RateLists = RateListsApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                RateLists.success = jsonObject.get("success").asBoolean

                if(RateLists.success==true){
                    if(jsonObject.get("data") is JsonArray){
                        val obj = jsonObject.get("data").asJsonArray
                        for(i in obj){
                            val PayrollRateListsData : RateListsData = JsonUtils.parseJson<RateListsData>(i.toString())
                            RateLists.rateLists.add(PayrollRateListsData)
                        }
                    }
                }
            }

            return RateLists
        }

    }
}