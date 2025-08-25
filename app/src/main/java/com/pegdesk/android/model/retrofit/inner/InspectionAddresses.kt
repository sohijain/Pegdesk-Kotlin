package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.database.entities.LocationEntity
import com.pegdesk.android.removeNulls
import com.pegdesk.android.utils.JsonUtils
import org.json.JSONObject

data class InspectionAddresses(

	@field:SerializedName("start_location")
	val startLocation: AddressLocation? = null,

	@field:SerializedName("end_location")
	val endLocation: AddressLocation? = null
) {
	fun toRequestJson(): JSONObject {
		val string = JsonUtils.toJson(this)
		val jsonObject = JSONObject(string)

		// ✅ FIX: Smart cast safe location handling
		val startLocationValue = startLocation
		if (startLocationValue != null) {
			jsonObject.put("start_location", startLocationValue.toRequestJson())
		} else {
			jsonObject.remove("start_location")
		}

		val endLocationValue = endLocation
		if (endLocationValue != null) {
			jsonObject.put("end_location", endLocationValue.toRequestJson())
		} else {
			jsonObject.remove("end_location")
		}

		val returnObject = jsonObject.removeNulls()
		return returnObject
	}

    companion object{
		fun getFromEntity(startEntity:LocationEntity?,endEntity: LocationEntity?):InspectionAddresses{
			return InspectionAddresses(startEntity?.fromEntity(),endEntity?.fromEntity())
		}

	}

}