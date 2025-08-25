package com.app.immortal.models

import com.google.gson.*
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllSwapData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CHICheckData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.DetailedSwapData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class GetOneSwapRequestApiResponse : BaseApiResponse() {

    var swapRequestDetailsList : DetailedSwapData?=null


    class GetOneSwapRequestDeserializer : JsonDeserializer<GetOneSwapRequestApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): GetOneSwapRequestApiResponse? {
            val swapDetailsApi = GetOneSwapRequestApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                swapDetailsApi.success = jsonObject.get("success").asBoolean
            }

            if (jsonObject.get("data") is JsonObject) {
                val obj = jsonObject.get("data").asJsonObject

                swapDetailsApi.swapRequestDetailsList = Gson().fromJson(obj, DetailedSwapData::class.java)
            }

            else {
                if (jsonObject.has("code")) {
                    swapDetailsApi.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")){
                    swapDetailsApi.message = jsonObject.get("message").asString
                }
            }
            return swapDetailsApi
        }

    }
}