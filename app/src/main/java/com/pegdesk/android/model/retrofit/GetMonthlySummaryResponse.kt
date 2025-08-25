package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.AccountsInfoItem

data class GetMonthlySummaryResponse(
	@field:SerializedName("data")
	val summaryItem: List<MonthlySummaryItem>? = null
):BaseResponse()


data class MonthlySummaryItem(
	val item_name: String,
	val quantity: Int,
	val cost: Int?, // Assuming cost can be null or an integer
	val total: Int
)