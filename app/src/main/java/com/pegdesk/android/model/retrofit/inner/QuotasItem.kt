package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName

data class QuotasItem(

	@field:SerializedName("account_id")
	val accountId: String? = null,

	@field:SerializedName("quota_year")
	val quotaYear: String? = null,

	@field:SerializedName("updated_at")
	val updatedAt: String? = null,

	@field:SerializedName("quota_amount")
	val quotaAmount: Int? = null,

	@field:SerializedName("created_at")
	val createdAt: String? = null,

	@field:SerializedName("id")
	val id: String? = null
)