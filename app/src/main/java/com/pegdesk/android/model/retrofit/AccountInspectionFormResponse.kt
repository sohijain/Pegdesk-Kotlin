package com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.InspectionFormItem

data class AccountInspectionFormResponse(

	@field:SerializedName("count")
	val count: Int? = null,

	@field:SerializedName("inspection_form")
	val inspectionForm: List<InspectionFormItem>? = null
):BaseResponse()