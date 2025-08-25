package com.app.immortal.models

import com.google.gson.JsonArray
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.model.response.TimeSheetLists
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class TimesheetListsApiResponse : BaseApiResponse() {

    var timesheetList : ArrayList<TimeSheetLists> = ArrayList()

    var total : String?=null

    class GetTimesheetsDeserializer : JsonDeserializer<TimesheetListsApiResponse>{
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): TimesheetListsApiResponse? {
            val PayrollTimeSheets = TimesheetListsApiResponse()
            val jsonObject = json!!.asJsonObject
            if(jsonObject.has("success")){
                PayrollTimeSheets.success = jsonObject.get("success").asBoolean

                if(PayrollTimeSheets.success==true){
                    if(jsonObject.get("data") is JsonArray){
                        val obj = jsonObject.get("data").asJsonArray
                        for(i in obj){
                            val PayrollTimesheetData : TimeSheetLists = JsonUtils.parseJson<TimeSheetLists>(i.toString())
                            PayrollTimeSheets.timesheetList.add(PayrollTimesheetData)
                        }
                    }
                }
            }
            if(jsonObject.has("total")){
                PayrollTimeSheets.total= jsonObject.get("total").asString
            }
            return PayrollTimeSheets
        }

    }
}