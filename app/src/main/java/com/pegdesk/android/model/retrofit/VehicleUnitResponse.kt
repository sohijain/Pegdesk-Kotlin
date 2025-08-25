package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.LogbookQuestionData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.UnitData

data class VehicleUnitResponse (

    @SerializedName("data" ) var unitData : ArrayList<UnitData> = arrayListOf()

): BaseResponse()