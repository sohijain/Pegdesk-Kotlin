package com.app.immortal.models

import com.google.gson.JsonArray
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.model.response.PayrollFrontlineUserLists
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class PayrollFrontlineUserApiResponse : BaseApiResponse() {

    var payrollFrontlineUserList : ArrayList<PayrollFrontlineUserLists> = ArrayList()

    var users_count : String?=null

    class GetPayrollFrontlineUserDeserializer : JsonDeserializer<PayrollFrontlineUserApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): PayrollFrontlineUserApiResponse? {
            val PayrollFrontlineUser = PayrollFrontlineUserApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                PayrollFrontlineUser.success = jsonObject.get("success").asBoolean

                if(PayrollFrontlineUser.success==true){
                    if(jsonObject.get("frontlines") is JsonArray){
                        val obj = jsonObject.get("frontlines").asJsonArray
                        for(i in obj){
                            val PayrollFrontlineUserData : PayrollFrontlineUserLists = JsonUtils.parseJson<PayrollFrontlineUserLists>(i.toString())
                            PayrollFrontlineUser.payrollFrontlineUserList.add(PayrollFrontlineUserData)
                        }
                    }
                }
            }
            if(jsonObject.has("users_count")){
                PayrollFrontlineUser.users_count= jsonObject.get("users_count").asString
            }
            return PayrollFrontlineUser
        }

    }
}