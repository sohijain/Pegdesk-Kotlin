package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.model.response.Slot
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class GetShiftAndTimeApiResponse : BaseApiResponse() {

    var getAllShiftAndTime : List<GetShiftAndTimeData>? = null
    var shift : Shift? = null
    var slots : Slot? = null
    class GetShiftAndTimeDeserializer : JsonDeserializer<GetShiftAndTimeApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): GetShiftAndTimeApiResponse? {
            val shiftScheduleApi = GetShiftAndTimeApiResponse()
            val jsonObject = json?.asJsonObject

            if (jsonObject != null) {
                if (jsonObject.has("success")) {
                    shiftScheduleApi.success = jsonObject.get("success").asBoolean
                }
                if (jsonObject.has("data")) {
                    val dataArray = jsonObject.getAsJsonArray("data")
                    shiftScheduleApi.getAllShiftAndTime = dataArray.map {
                        Gson().fromJson(it, GetShiftAndTimeData::class.java)
                    }
                }
                if (jsonObject.has("shift")) {
                    val shiftObject = jsonObject.getAsJsonObject("shift")
                    shiftScheduleApi.shift = Gson().fromJson(shiftObject, Shift::class.java)
                    shiftScheduleApi.slots = Gson().fromJson(shiftObject, Slot::class.java)
                }
                if (jsonObject.has("code")) {
                    shiftScheduleApi.code = jsonObject.get("code").asString
                }
                if (jsonObject.has("message")) {
                    shiftScheduleApi.message = jsonObject.get("message").asString
                }
            }

            return shiftScheduleApi
        }
    }

//    var getAllShiftAndTime: ArrayList<GetShiftAndTimeData> = ArrayList()
//    var total: Int? = null
//
//    class GetShiftAndTimeDeserializer : JsonDeserializer<GetShiftAndTimeApiResponse> {
//        override fun deserialize(
//            json: JsonElement?,
//            typeOfT: Type?,
//            context: JsonDeserializationContext?
//        ): GetShiftAndTimeApiResponse? {
//            val shiftAndTime = GetShiftAndTimeApiResponse()
//            val jsonObject = json?.asJsonObject
//
//            if (jsonObject != null) {
//                if (jsonObject.has("success")) {
//                    shiftAndTime.success = jsonObject.get("success").asBoolean
//                    if (shiftAndTime.success == true) {
//                        if (jsonObject.get("data") is JsonArray) {
//                            val dataArray = jsonObject.getAsJsonArray("data")
//                            for (i in dataArray) {
//                                val shiftAndTimeData: GetShiftAndTimeData =
//                                    JsonUtils.parseJson<GetShiftAndTimeData>(i.toString())
//                                shiftAndTime.getAllShiftAndTime.add(shiftAndTimeData)
//                            }
//                        }
//                    }
//                }
//
//                if (jsonObject.has("total")) {
//                    shiftAndTime.total = jsonObject.get("total").asInt
//                } else {
//                    if (jsonObject.has("code")) {
//                        shiftAndTime.code = jsonObject.get("code").asString
//                    }
//                    if (jsonObject.has("message")) {
//                        shiftAndTime.message = jsonObject.get("message").asString
//                    }
//                }
//            }
//
//            return shiftAndTime
//        }
   // }

}