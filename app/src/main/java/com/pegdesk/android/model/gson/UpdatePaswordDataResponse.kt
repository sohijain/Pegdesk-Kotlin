package com.pegdesk.android.model.gson

import com.google.gson.Gson
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.model.response.ResetPasswordResponse
import java.lang.reflect.Type

class UpdatePaswordDataResponse {

    var resetPassword:ResetPasswordResponse ? = null

    class UpdatePasswordApiDeserializer : JsonDeserializer<UpdatePaswordDataResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): UpdatePaswordDataResponse {
            val response = UpdatePaswordDataResponse()
            val jsonObject = json!!.asJsonObject

            response.resetPassword = Gson().fromJson(jsonObject, ResetPasswordResponse::class.java)

            return response
        }
    }
}