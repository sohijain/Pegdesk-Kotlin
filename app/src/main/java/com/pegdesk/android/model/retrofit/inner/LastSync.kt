package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName

data class LastSync(

    @field:SerializedName("area")
	val area: Area? = null,

    @field:SerializedName("date")
	val date: String? = null,

    @field:SerializedName("reason")
	val reason: Any? = null,

    @field:SerializedName("scanned_at")
	val scannedAt: String? = null,

    @field:SerializedName("captured_time")
	val capturedTime: Any? = null,

    @field:SerializedName("address_id")
	val addressId: Any? = null,

    @field:SerializedName("created_at")
	val createdAt: String? = null,

    @field:SerializedName("timeslot_id")
	val timeslotId: String? = null,

    @field:SerializedName("area_id")
	val areaId: String? = null,

    @field:SerializedName("updated_at")
	val updatedAt: String? = null,

    @field:SerializedName("user_id")
	val userId: String? = null,

    @field:SerializedName("timeslot")
	val timeslot: Timeslot? = null,

    @field:SerializedName("app_scanned_at")
	val appScannedAt: String? = null,

    @field:SerializedName("id")
	val id: String? = null,

    @field:SerializedName("user")
	val user: QRUser? = null,

    @field:SerializedName("status")
	val status: String? = null
)