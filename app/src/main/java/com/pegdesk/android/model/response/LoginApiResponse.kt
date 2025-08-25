package com.pegdesk.android.model.response

import com.google.gson.Gson
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import java.lang.reflect.Type


class LoginApiResponse {
    var loginData: LoginModel? = null

    class LoginApiDeserializer : JsonDeserializer<LoginApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): LoginApiResponse {
            val loginApi = LoginApiResponse()
            val jsonObject = json!!.asJsonObject
            loginApi.loginData = Gson().fromJson(jsonObject, LoginModel::class.java)

            return loginApi
        }
    }
}
