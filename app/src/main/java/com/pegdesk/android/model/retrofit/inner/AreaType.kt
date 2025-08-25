package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName

data class AreaType(

	@field:SerializedName("active_status")
	val activeStatus: String? = null,

	@field:SerializedName("name")
	val name: String? = null,

	@field:SerializedName("id")
	val id: String? = null
)
