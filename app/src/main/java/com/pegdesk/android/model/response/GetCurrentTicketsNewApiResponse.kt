package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class GetCurrentTicketsNewApiResponse : BaseApiResponse() {

    var getCurrentNewTickets : List<CurrentTicketNewData>? = null

    class GetCurrentTicketsNewDeserializer : JsonDeserializer<GetCurrentTicketsNewApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): GetCurrentTicketsNewApiResponse? {
            val currentTicketApi = GetCurrentTicketsNewApiResponse()
            val jsonObject = json?.asJsonObject

            if (jsonObject != null) {
                if (jsonObject.has("success")) {
                    currentTicketApi.success = jsonObject.get("success").asBoolean
                }
                if (jsonObject.has("data")) {
                    val dataArray = jsonObject.getAsJsonArray("data")
                    currentTicketApi.getCurrentNewTickets = dataArray.map {
                        Gson().fromJson(it, CurrentTicketNewData::class.java)
                    }
                }

                if (jsonObject.has("code")) {
                    currentTicketApi.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")) {
                    currentTicketApi.message = jsonObject.get("message").asString
                }
            }

            return currentTicketApi
        }
    }

}