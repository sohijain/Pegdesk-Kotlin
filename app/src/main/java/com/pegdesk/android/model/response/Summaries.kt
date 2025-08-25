package com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class Summaries(
    @SerializedName("daily_hours") var dailyHours: String? = null,
    @SerializedName("daily") var daily: Boolean? = null,
    @SerializedName("weekly") var weekly: Boolean? = null,
    @SerializedName("monthly") var monthly: Boolean? = null
)
