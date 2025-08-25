package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class GetCurrentTicketsApiResponse : BaseApiResponse() {

    var getCurrentTickets : List<CurrentTicketData>? = null

    var total : String?=null

    class GetCurrentTicketsDeserializer : JsonDeserializer<GetCurrentTicketsApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): GetCurrentTicketsApiResponse? {
            val currentTicketApi = GetCurrentTicketsApiResponse()
            val jsonObject = json?.asJsonObject

            if (jsonObject != null) {
                if (jsonObject.has("success")) {
                    currentTicketApi.success = jsonObject.get("success").asBoolean
                }
                if (jsonObject.has("data")) {
                    val dataArray = jsonObject.getAsJsonArray("data")
                    currentTicketApi.getCurrentTickets = dataArray.map {
                        Gson().fromJson(it, CurrentTicketData::class.java)
                    }
                }

                if(jsonObject.has("total")){
                    currentTicketApi.total= jsonObject.get("total").asString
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