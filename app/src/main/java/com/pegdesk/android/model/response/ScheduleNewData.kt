package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName


data class ScheduleNewDatas (
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("name")
    var name: String?= null,
    @SerializedName("start_date")
    var start_date: String?= null,
    @SerializedName("end_date")
    var end_date: String?= null,
    @SerializedName("company")
    var manager: Company? = null
)

data class Company(
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("name")
    var name: String? = null,
    @SerializedName("company_number")
    var company_number: String? = null
)