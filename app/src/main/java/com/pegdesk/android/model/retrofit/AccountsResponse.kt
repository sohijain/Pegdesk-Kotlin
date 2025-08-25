package com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.AccountsInfoItem

data class AccountsResponse(

	@field:SerializedName("count")
	val count: Int? = null,

	@field:SerializedName("accounts")
	val accounts: List<AccountsInfoItem>? = null
):BaseResponse()

