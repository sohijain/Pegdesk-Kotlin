package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class getShiftListIdData(
    @SerializedName("id")
    val id: Int?,

    @SerializedName("start_date")
    val startDate: String?= null,

    @SerializedName("end_date")
    val endDate: String?= null,

    @SerializedName("start_time")
    val startTime: String?= null,

    @SerializedName("end_time")
    val endTime: String?= null,

    @SerializedName("notes")
    val notes: String?= null,

    @SerializedName("status")
    val status: String?= null,

    @SerializedName("user_id")
    val userId: String? = null
)