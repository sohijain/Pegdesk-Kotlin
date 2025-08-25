package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.PhotoUrls

data class CreateSummary(
    val year: Int,
    val month: Int,
    val fte: Int,
    val working_days: Int,
    val square_footage: Int,
    val average_cost_per_day: Double,
    val monthly_cost_per_fte: Double,
    val total_monthly_cost: Double,
    val cost_per_sq_ft: Double,
    val account_id: Int
) {
    fun individualItemToJsonObject(): JsonObject {
        val mainObject = JsonObject()

        mainObject.addProperty("year", year)
        mainObject.addProperty(
            "month",
            month
        ) // Assuming you want to keep the JSON key similar to the example
        mainObject.addProperty("fte", fte)
        mainObject.addProperty("working_days", working_days)
        mainObject.addProperty("square_footage", square_footage)
        mainObject.addProperty("average_cost_per_day", average_cost_per_day)
        mainObject.addProperty("monthly_cost_per_fte", monthly_cost_per_fte)
        mainObject.addProperty("total_monthly_cost", total_monthly_cost)
        mainObject.addProperty("cost_per_sq_ft", cost_per_sq_ft)
        mainObject.addProperty("account_id", account_id)

        return mainObject
    }
}