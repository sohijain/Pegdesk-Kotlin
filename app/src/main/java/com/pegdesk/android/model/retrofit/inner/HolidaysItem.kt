package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName

data class HolidaysItem(

	@field:SerializedName("holiday_reason")
	val holidayReason: String? = null,

	@field:SerializedName("holiday_date")
	val holidayDate: String? = null,

	@field:SerializedName("active_status")
	val activeStatus: String? = null,

	@field:SerializedName("updated_at")
	val updatedAt: String? = null,

	@field:SerializedName("created_at")
	val createdAt: String? = null,

	@field:SerializedName("id")
	val id: String? = null,

	@field:SerializedName("is_recurring")
	val isRecurring: Boolean? = null
)
