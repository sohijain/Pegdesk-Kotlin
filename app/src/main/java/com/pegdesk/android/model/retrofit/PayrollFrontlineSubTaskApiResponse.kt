package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.JsonArray
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.model.response.PayrollFrontLineSubTaskData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class PayrollFrontlineSubTaskApiResponse : BaseApiResponse() {
    
var  payrollFrontlineSubTaskList: ArrayList<PayrollFrontLineSubTaskData> = ArrayList()

    var total : Int?=null


    class PayrollFrontlineSubTaskDeserializer : JsonDeserializer<PayrollFrontlineSubTaskApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): PayrollFrontlineSubTaskApiResponse? {
            val PayrollFrontlineSubTask = PayrollFrontlineSubTaskApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                PayrollFrontlineSubTask.success = jsonObject.get("success").asBoolean
                if(PayrollFrontlineSubTask.success==true){
                    if(jsonObject.get("data") is JsonArray){
                        val obj = jsonObject.get("data").asJsonArray
                        for(i in obj){
                            val FrontlineSubTaskData : PayrollFrontLineSubTaskData = JsonUtils.parseJson<PayrollFrontLineSubTaskData>(i.toString())
                            PayrollFrontlineSubTask.payrollFrontlineSubTaskList.add(FrontlineSubTaskData)
                        }
                    }
                }
            }
            if(jsonObject.has("total")){
               PayrollFrontlineSubTask.total= jsonObject.get("total").asInt
            }
            else {
                if (jsonObject.has("code")) {
                    PayrollFrontlineSubTask.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")){
                    PayrollFrontlineSubTask.message = jsonObject.get("message").asString
                }
            }
            return PayrollFrontlineSubTask
        }

    }
}