package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.InspectionItem
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllShiftData

data class AvailablityResponse(

	@field:SerializedName("total")
	val total: Int? = null,


	@field:SerializedName("data")
	val allAvailableData: List<AvailablityData>? = null,

):BaseResponse()