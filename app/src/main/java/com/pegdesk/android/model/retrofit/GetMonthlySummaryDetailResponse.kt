package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.AccountsInfoItem

data class GetMonthlySummaryDetailResponse(
	@field:SerializedName("data")
	val costData: List<CostData>? = null
):BaseResponse()


data class CostData(
	val id: Int,
	@SerializedName("account_id")
	val accountId: String,
	val year: Int,
	val month: Int,
	val fte: Int,
	@SerializedName("working_days")
	val workingDays: Int,
	@SerializedName("square_footage")
	val squareFootage: Int,
	@SerializedName("average_cost_per_day")
	val averageCostPerDay: Double,
	@SerializedName("monthly_cost_per_fte")
	val monthlyCostPerFte: Double,
	@SerializedName("cost_per_sq_ft")
	val costPerSqFt: Double,
	@SerializedName("created_at")
	val createdAt: String,
	@SerializedName("updated_at")
	val updatedAt: String,
	@SerializedName("total_monthly_cost")
	val totalMonthlyCost: Int
)
