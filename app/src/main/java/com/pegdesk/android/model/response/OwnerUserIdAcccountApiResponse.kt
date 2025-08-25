package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.Gson
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import java.lang.reflect.Type


class OwnerUserIdAcccountApiResponse {
    var ownerUserData: OwnerUserIdModel? = null

    class OwnerUserApiDeserializer : JsonDeserializer<OwnerUserIdAcccountApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): OwnerUserIdAcccountApiResponse {
            val loginApi = OwnerUserIdAcccountApiResponse()
            val jsonObject = json!!.asJsonObject
            loginApi.ownerUserData = Gson().fromJson(jsonObject, OwnerUserIdModel::class.java)

            return loginApi
        }
    }
}
