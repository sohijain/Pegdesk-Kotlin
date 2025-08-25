package com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse

data class ConfigCountResponse(

	@field:SerializedName("rating_types")
	val ratingTypes: String? = null,

	@field:SerializedName("account_users")
	val accountUsers: Int? = null,

	@field:SerializedName("inspection_forms")
	val inspectionForms: Int? = null,

	@field:SerializedName("categories")
	val categories: String? = null,

	@field:SerializedName("accounts")
	val accounts: String? = null,

	@field:SerializedName("users_mode")
	val usersMode: String? = null
): BaseResponse()
