package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.Slot

data class SwapSlotData(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("slot")
    var slot: Slot
)

data class ShiftTimeItem(
    val startTime: String,
    val endTime: String,
    val zoneAbbreviation: String
)