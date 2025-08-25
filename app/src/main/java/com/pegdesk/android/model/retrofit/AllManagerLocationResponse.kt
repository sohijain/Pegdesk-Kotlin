package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.CategoriesItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.LocationData

data class AllManagerLocationResponse(
	val count: String,
	@field:SerializedName("locations")
	val locations: List<LocationData>? = null
):BaseResponse()