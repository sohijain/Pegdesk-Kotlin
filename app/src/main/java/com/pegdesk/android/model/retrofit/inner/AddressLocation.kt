package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.database.entities.LocationEntity
import com.pegdesk.android.removeNulls
import com.pegdesk.android.utils.JsonUtils
import org.json.JSONObject

data class AddressLocation(

	@field:SerializedName("id")
	val id: String = PegDeskApp.getLocalID(),

	@field:SerializedName("latitude")
	val latitude: Double? = null,

	@field:SerializedName("longitude")
	val longitude: Double? = null,

	@field:SerializedName("address")
	val address: String? = null,

	@field:SerializedName("formatted_address")
	val formattedAddress: String? = null,


	@field:SerializedName("city")
	val city: String? = null,

	@field:SerializedName("state")
	val state: String? = null,

	@field:SerializedName("country")
	val country: String? = null,


	@field:SerializedName("zip")
	val zip: String? = null,

	@field:SerializedName("timezone")
	val timezone: String? = null,

	@field:SerializedName("created_at")
	val createdAt: String? = null,

	@field:SerializedName("updated_at")
	val updatedAt: String? = null,

	) {
    fun readableAddress(): String? {
		formattedAddress?.let{
			return it
		}

		return  "${city ?: ""} ${state ?: ""}"
    }

	fun toEntity() : LocationEntity{
		return LocationEntity(id!!,latitude,longitude,address,formattedAddress,
		city,state,country,zip,timezone,createdAt,updatedAt)
	}

		fun toRequestJson(): JSONObject {
			val string = JsonUtils.toJson(this)
			val jsonObject = JSONObject(string)
			jsonObject.remove("updated_at")
			jsonObject.remove("created_at")
			if(id.contains("loc_")){
				jsonObject.remove(id)
			}
			val returnObject = jsonObject.removeNulls()
			return returnObject
		}
}

fun LocationEntity.fromEntity() : AddressLocation {
	return AddressLocation(id!!,latitude,longitude,address,formatted_address,
		city,state,country,zip,timezone,created_at,updated_at)
}