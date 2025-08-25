package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.*
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class EditShiftApiResponse : BaseApiResponse() {

    var getEditShift : AllShiftData?=null
    var total : Int?=null


    class EditShiftDeserializer : JsonDeserializer<EditShiftApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): EditShiftApiResponse? {
            val ShiftAPI = EditShiftApiResponse()
            val jsonObject = json!!.asJsonObject

            if (jsonObject.has("success")) {
                ShiftAPI.success = jsonObject.get("success").asBoolean
            }
            if(jsonObject.has("data")){
                val obj = jsonObject.get("data").asJsonObject
                ShiftAPI.getEditShift = Gson().fromJson(obj,AllShiftData::class.java)
            }

            if(jsonObject.has("total")){
                ShiftAPI.total= jsonObject.get("total").asInt
            }
            else {
                if (jsonObject.has("code")) {
                    ShiftAPI.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")){
                    ShiftAPI.message = jsonObject.get("message").asString
                }
            }
            return ShiftAPI
        }

    }
}