package com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.UserItem

data class AcountUsersConfigResponse(

	@field:SerializedName("count")
	val count: String? = null,

	@field:SerializedName("users")
	val users: List<UserItem>? = null
) : BaseResponse()