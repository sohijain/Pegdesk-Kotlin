package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.Gson
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import java.lang.reflect.Type

class PayrollSubTaskTicktsApiResponse : BaseApiResponse(){
    
    var payrollSubTaskTicktData :SubTicketDetailsData?= null
    
    class PayrollSubTaskTicktsApiDeserializer : JsonDeserializer<PayrollSubTaskTicktsApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): PayrollSubTaskTicktsApiResponse {
            val SubTaskTickt = PayrollSubTaskTicktsApiResponse()
            val jsonObject = json!!.asJsonObject
            if (jsonObject.has("user")) {
                if (jsonObject.get("user").isJsonObject){
                    val obj = jsonObject.get("user").asJsonObject
                    val gson = Gson()
                    SubTaskTickt.payrollSubTaskTicktData = gson.fromJson(obj, SubTicketDetailsData::class.java)
                }
            }

            else {
                if (jsonObject.has("code")) {
                    SubTaskTickt.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")) {
                    SubTaskTickt.message = jsonObject.get("message").asString
                }

            }
            return SubTaskTickt
        }

    }
}