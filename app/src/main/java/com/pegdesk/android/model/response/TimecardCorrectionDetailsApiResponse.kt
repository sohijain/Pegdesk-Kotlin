package com.app.immortal.models

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.model.response.TimeCardCorrectionsLists
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class TimecardCorrectionDetailsApiResponse : BaseApiResponse() {

    var timecardCorrectionDetail: TimeCardCorrectionsLists? = null

    class GetTimeCardCorrectionsDeserializer : JsonDeserializer<TimecardCorrectionDetailsApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): TimecardCorrectionDetailsApiResponse? {
            val payrollTimeCardCorrections = TimecardCorrectionDetailsApiResponse()

            val jsonObject = json!!.asJsonObject

            if (jsonObject.has("success")) {
                payrollTimeCardCorrections.success = jsonObject.get("success").asBoolean

                if (payrollTimeCardCorrections.success == true && jsonObject.has("data")) {
                    val dataElement = jsonObject.getAsJsonObject("data")

                    if (dataElement.isJsonObject) {
                        val payrollFrontlineUserData: TimeCardCorrectionsLists =
                            JsonUtils.parseJson<TimeCardCorrectionsLists>(dataElement.toString())
                        payrollTimeCardCorrections.timecardCorrectionDetail = payrollFrontlineUserData
                    }
                }
            }

            return payrollTimeCardCorrections
        }
    }
}