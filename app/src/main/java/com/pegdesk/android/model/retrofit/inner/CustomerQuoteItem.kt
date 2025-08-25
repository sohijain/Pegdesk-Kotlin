package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName

data class CustomerQuoteItem(

	@field:SerializedName("active_status")
	val activeStatus: String? = null,

	@field:SerializedName("updated_at")
	val updatedAt: String? = null,

	@field:SerializedName("quote_id")
	val quoteId: String? = null,

	@field:SerializedName("created_at")
	val createdAt: String? = null,

	@field:SerializedName("id")
	val id: Int? = null,

	@field:SerializedName("customer_id")
	val customerId: String? = null,

	@field:SerializedName("user")
	val user: UserItem? = null
)