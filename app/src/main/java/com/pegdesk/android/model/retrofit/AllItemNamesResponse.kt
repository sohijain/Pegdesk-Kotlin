package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.CategoriesItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.LocationData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.ProductsData

data class AllItemNamesResponse(
	@field:SerializedName("products")
	val items: List<ProductsData>? = null
):BaseResponse()