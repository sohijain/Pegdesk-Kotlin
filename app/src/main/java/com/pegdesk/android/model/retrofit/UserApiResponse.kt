package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.reflect.TypeToken
import com.pegdesk.android.managers.retrofit.UserApi
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllShiftData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllSwapData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.FrontlineUserLists
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetAllShiftApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetShiftScheduleDetailsApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ShiftScheduleDetailsData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class UserApiResponse : BaseApiResponse() {
    var frontlineList: List<FrontLineListUsers>? = null
    var total: Int? = null

    class AllUserDeserializer : JsonDeserializer<UserApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): UserApiResponse {
            val userApiResponse = UserApiResponse()
            val jsonObject = json!!.asJsonObject
            if (jsonObject.has("success")) {
                userApiResponse.success = jsonObject.get("success").asBoolean
            }
            if (jsonObject.has("data")) {
                val obj = jsonObject.get("data").asJsonArray
                userApiResponse.frontlineList = Gson().fromJson(
                    obj,
                    object : TypeToken<List<FrontLineListUsers>>() {}.type
                )
            }
            if (jsonObject.has("code")) {
                userApiResponse.code = jsonObject.get("code").asString
            }
            if (jsonObject.has("message")) {
                userApiResponse.message = jsonObject.get("message").asString
            }
            return userApiResponse
        }
    }
}

