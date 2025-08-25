package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.*
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class FrontlineMyshiftsApiResponse : BaseApiResponse() {

    var MyShifts : ArrayList<MyShiftsData> = ArrayList()
    var total : String?=null


    class MyShiftRequestDeserializer : JsonDeserializer<FrontlineMyshiftsApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): FrontlineMyshiftsApiResponse? {
            val MyShiftsAPI = FrontlineMyshiftsApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                MyShiftsAPI.success = jsonObject.get("success").asBoolean
                if(MyShiftsAPI.success==true){
                    if(jsonObject.get("data") is JsonArray){
                        val obj = jsonObject.get("data").asJsonArray
                        for(i in obj){
                            val OverrideData : MyShiftsData = JsonUtils.parseJson<MyShiftsData>(i.toString())
                            MyShiftsAPI.MyShifts.add(OverrideData)
                        }
                    }
                }
            }
            if(jsonObject.has("total")){
                MyShiftsAPI.total= jsonObject.get("total").asString
            }
            else {
                if (jsonObject.has("code")) {
                    MyShiftsAPI.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")){
                    MyShiftsAPI.message = jsonObject.get("message").asString
                }
            }
            return MyShiftsAPI
        }

    }
}