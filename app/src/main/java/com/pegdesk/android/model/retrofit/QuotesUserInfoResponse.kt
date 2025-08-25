package com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.UserItem

data class QuotesUserInfoResponse(

	@field:SerializedName("user_info")
	val users: List<UserItem>? = null,

):BaseResponse()