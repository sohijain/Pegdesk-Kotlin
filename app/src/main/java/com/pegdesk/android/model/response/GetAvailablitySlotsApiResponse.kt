package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class GetAvailablitySlotsApiResponse : BaseApiResponse() {

    var getAvailableAndTime : List<GetAvailabilitySlotsData>? = null

    class GetAvailablitySlotsDeserializer : JsonDeserializer<GetAvailablitySlotsApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): GetAvailablitySlotsApiResponse? {
            val shiftAvailableApi = GetAvailablitySlotsApiResponse()
            val jsonObject = json?.asJsonObject

            if (jsonObject != null) {
                if (jsonObject.has("success")) {
                    shiftAvailableApi.success = jsonObject.get("success").asBoolean
                }
                if (jsonObject.has("data")) {
                    val dataArray = jsonObject.getAsJsonArray("data")
                    shiftAvailableApi.getAvailableAndTime = dataArray.map {
                        Gson().fromJson(it, GetAvailabilitySlotsData::class.java)
                    }
                }

                if (jsonObject.has("code")) {
                    shiftAvailableApi.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")) {
                    shiftAvailableApi.message = jsonObject.get("message").asString
                }
            }

            return shiftAvailableApi
        }
    }

}