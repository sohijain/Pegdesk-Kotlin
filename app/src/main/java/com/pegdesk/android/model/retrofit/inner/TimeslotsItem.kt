package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName

data class TimeslotsItem(

	@field:SerializedName("start_time")
	val startTime: String? = null,

	@field:SerializedName("updated_at")
	val updatedAt: String? = null,

	@field:SerializedName("start_time_zone")
	val startTimeZone: String? = null,

	@field:SerializedName("timezone")
	val timezone: String? = null,

	@field:SerializedName("start_time_utc")
	val startTimeUtc: String? = null,

	@field:SerializedName("created_at")
	val createdAt: String? = null,

	@field:SerializedName("id")
	val id: String? = null,

	@field:SerializedName("area_id")
	val areaId: String? = null
)