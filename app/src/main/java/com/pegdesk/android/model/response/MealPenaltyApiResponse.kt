package com.app.immortal.models

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.repository.com.pegdesk.android.model.response.MealPenaltyData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.TimeCardCorrectionsLists
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import com.pegdesk.android.utils.JsonUtils
import java.lang.reflect.Type

class MealPenaltyApiResponse : BaseApiResponse() {

    var mealPenalty: MealPenaltyData? = null

    class MealPenaltyDeserializer : JsonDeserializer<MealPenaltyApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): MealPenaltyApiResponse? {
            val payrollMealPenalty = MealPenaltyApiResponse()

            val jsonObject = json!!.asJsonObject

            if (jsonObject.has("success")) {
                payrollMealPenalty.success = jsonObject.get("success").asBoolean

                if (payrollMealPenalty.success == true && jsonObject.has("data")) {
                    val dataElement = jsonObject.getAsJsonObject("data")

                    if (dataElement.isJsonObject) {
                        val payrollFrontlineUserData: MealPenaltyData =
                            JsonUtils.parseJson<MealPenaltyData>(dataElement.toString())
                        payrollMealPenalty.mealPenalty = payrollFrontlineUserData
                    }
                }
            }

            return payrollMealPenalty
        }
    }
}