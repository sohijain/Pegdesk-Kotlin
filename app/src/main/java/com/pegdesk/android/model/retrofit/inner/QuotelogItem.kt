package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName

data class QuotelogItem(

	@field:SerializedName("user_role")
	val userRole: String? = null,

	@field:SerializedName("active_status")
	val activeStatus: String? = null,

	@field:SerializedName("updated_at")
	val updatedAt: String? = null,

	@field:SerializedName("user_id")
	val userId: String? = null,

	@field:SerializedName("timezone")
	val timezone: String? = null,

	@field:SerializedName("quote_id")
	val quoteId: String? = null,

	@field:SerializedName("score_value")
	val scoreValue: String? = null,

	@field:SerializedName("created_at")
	val createdAt: String? = null,

	@field:SerializedName("id")
	val id: Int? = null,

	@field:SerializedName("user")
	val user: UserItem? = null,

	@field:SerializedName("content")
	val content: Any? = null,

	@field:SerializedName("status")
	val status: String? = null
)