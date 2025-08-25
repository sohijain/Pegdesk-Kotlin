package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class MealPenaltyData(
    @SerializedName("mealPenalty")
    var mealPenalty: String? = null,
    @SerializedName("shiftSlot")
    var shiftSlot: ShiftSlotData,
    @SerializedName("mealPenaltyBreaks")
    var mealPenaltyBreaks: List<MealPenaltyBreaksData>
)