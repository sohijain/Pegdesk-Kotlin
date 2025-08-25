package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName


data class AreasItem(

	@field:SerializedName("timezone_config_id")
	val timezoneConfigId: Any? = null,

	@field:SerializedName("schedule_at")
	val scheduleAt: String? = null,

	@field:SerializedName("schedule_at_utc")
	val scheduleAtUtc: String? = null,

	@field:SerializedName("turn_off")
	val turnOff: Boolean? = null,

	@field:SerializedName("area_id")
	val areaId: String? = null,

	@field:SerializedName("timeslots")
	val timeslots: List<TimeslotsItem?>? = null,

	@field:SerializedName("qr_code_urls")
	val qrCodeUrls: PhotoUrls? = null,

	@field:SerializedName("active_status")
	val activeStatus: String? = null,

	@field:SerializedName("name")
	val name: String? = null,

	@field:SerializedName("qr_code")
	val qrCode: String? = null,

	@field:SerializedName("days")
	val days: List<Int?>? = null,

	@field:SerializedName("id")
	val id: String? = null,

	@field:SerializedName("account")
	val account: AccountsInfoItem? = null
)