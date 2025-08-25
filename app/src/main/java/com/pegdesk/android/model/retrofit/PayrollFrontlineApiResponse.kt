package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.JsonArray
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllNewLeaves
import com.pegdesk.android.repository.com.pegdesk.android.model.response.Datas
import com.pegdesk.android.repository.com.pegdesk.android.model.response.PayrollFrontLineData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class PayrollFrontlineApiResponse : BaseApiResponse() {
    
var  payrollFrontlineList: ArrayList<PayrollFrontLineData> = ArrayList()
    var total : Int?=null


    class PayrollFrontlineDeserializer : JsonDeserializer<PayrollFrontlineApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): PayrollFrontlineApiResponse? {
            val PayrollFrontline = PayrollFrontlineApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                PayrollFrontline.success = jsonObject.get("success").asBoolean
                if(PayrollFrontline.success==true){
                    if(jsonObject.get("data") is JsonArray){
                        val obj = jsonObject.get("data").asJsonArray
                        for(i in obj){
                            val FrontlineData : PayrollFrontLineData = JsonUtils.parseJson<PayrollFrontLineData>(i.toString())
                            PayrollFrontline.payrollFrontlineList.add(FrontlineData)
                        }
                    }
                }
            }
            if(jsonObject.has("total")){
               PayrollFrontline.total= jsonObject.get("total").asInt
            }
            else {
                if (jsonObject.has("code")) {
                    PayrollFrontline.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")){
                    PayrollFrontline.message = jsonObject.get("message").asString
                }
            }
            return PayrollFrontline
        }

    }
}