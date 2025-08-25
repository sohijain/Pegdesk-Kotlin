package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.InspectionItem
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllShiftData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ShiftListsData

data class ShiftDetailResponse(

	@field:SerializedName("total")
	val total: Int? = null,

	@field:SerializedName("data")
	val allShiftData: List<ShiftListsData>? = null,

	):BaseResponse()