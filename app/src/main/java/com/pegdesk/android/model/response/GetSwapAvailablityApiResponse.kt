package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.JsonArray
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class GetSwapAvailablityApiResponse : BaseApiResponse() {

    var getSwapSlots : ArrayList<SwapSlotData> = ArrayList()

    class getSwapAvailablityDeserializer  : JsonDeserializer<GetSwapAvailablityApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): GetSwapAvailablityApiResponse? {
            val apiResponse = GetSwapAvailablityApiResponse()
            val jsonObject = json!!.asJsonObject

            if (jsonObject.has("success")) {
                apiResponse.success = jsonObject.get("success").asBoolean

                if (apiResponse.success == true) {
                    if (jsonObject.get("data") is JsonArray) {
                        val obj = jsonObject.get("data").asJsonArray
                        for (element in obj) {
                            val dataItem: SwapSlotData = JsonUtils.parseJson<SwapSlotData>(element.toString())
                            apiResponse.getSwapSlots.add(dataItem)
                        }
                    }
                }
            } else {
                if (jsonObject.has("code")) {
                    apiResponse.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")) {
                    apiResponse.message = jsonObject.get("message").asString
                }
            }
            return apiResponse
        }
    }
}