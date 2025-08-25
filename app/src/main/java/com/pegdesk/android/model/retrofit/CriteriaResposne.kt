package com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse

data class CriteriaResposne(
    @SerializedName("criteria_count" )
    var criteriaCount : String? = null,
    @SerializedName("criteria")
    var criteria : ArrayList<CriteriaItem> = arrayListOf()

): BaseResponse()
