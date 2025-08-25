package com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.CategoriesItem

data class CategoriesResponse(

	@field:SerializedName("count")
	val count: Int? = null,

	@field:SerializedName("categories")
	val categories: List<CategoriesItem>? = null
):BaseResponse()