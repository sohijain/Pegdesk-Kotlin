package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.model.response.Slot
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class TeamChecklistApiResponse : BaseApiResponse() {

    var data: TeamChecklistData? = null

    class GetTeamChecklistDeserializer : JsonDeserializer<TeamChecklistApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): TeamChecklistApiResponse? {
            val response = TeamChecklistApiResponse()
            val jsonObject = json?.asJsonObject

            jsonObject?.let {
                response.success = it.get("success")?.asBoolean ?: false

                if (it.has("data")) {
                    response.data = Gson().fromJson(it.getAsJsonObject("data"), TeamChecklistData::class.java)
                }

                response.code = it.get("code")?.asString ?: ""
                response.message = it.get("message")?.asString ?: ""
            }

            return response
        }
    }
}