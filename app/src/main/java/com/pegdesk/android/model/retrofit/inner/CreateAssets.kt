package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName
import com.pegdesk.android.convertDateToIso
import com.pegdesk.android.model.response.PhotoUrls

data class CreateAssets(
    @SerializedName("name")
    var name: String? = null,

    @SerializedName("serial_number")
    var serialNumber: String? = null,

    @SerializedName("initial_quantity")
    var initialQuantity: Int? = null,

    @SerializedName("manufacture")
    var manufacture: String? = null,

    @SerializedName("supplier")
    var supplier: String? = null,

    @SerializedName("expiration_date")
    var expirationDate: String? = null,

    @SerializedName("purchase_date")
    var purchaseDate: String? = null,

    @SerializedName("initial_cost")
    var initialCost: Double? = null,

    @SerializedName("facility")
    var facility: String? = null,

    @SerializedName("location")
    var location: String? = null,

    @SerializedName("life_expectancy")
    var lifeExpectancy: String? = null,

    @SerializedName("cost_at_replacement")
    var costAtReplacement: Double? = null,

    @SerializedName("salvage_date")
    var salvageDate: String? = null,

    @SerializedName("manufacturer_serial_number")
    var manufacturerSerialNumber: String? = null,

    @SerializedName("type")
    var type: String = "asset",
    @SerializedName("active_status")
    var activeStatus: String = "active",
    var showDelete: Boolean = true,

    )
{
    fun checkAllDataPresentOrReturnError(): String? {
        if (name.isNullOrEmpty()) {
            return "Please enter Name"
        } else if (serialNumber.isNullOrEmpty()) {
            return "Please enter Serial Number"
        } else if (initialQuantity == null) {
            return "Please enter Quantity"
        } else if (manufacture.isNullOrEmpty()) {
            return "Please enter Manufacture"
        } else if (supplier.isNullOrEmpty()) {
            return "Please enter Supplier"
        } else if (expirationDate.isNullOrEmpty()) {
            return "Please enter Next Service Date"
        } else if (purchaseDate.isNullOrEmpty()) {
            return "Please enter Purchase Date"
        } else if (initialCost == null) {
            return "Please enter Initial Cost"
        } else if (facility.isNullOrEmpty()) {
            return "Please enter Facility"
        } else if (location.isNullOrEmpty()) {
            return "Please enter Location"
        }else if (lifeExpectancy.isNullOrEmpty()) {
            return "Please enter Life Expectancy"
        }else if (costAtReplacement == null) {
            return "Please enter Cost At Replacement"
        }else if (salvageDate.isNullOrEmpty()) {
            return "Please enter Salvage Date"
        }else if (manufacturerSerialNumber.isNullOrEmpty()) {
            return "Please enter Manufacturer Serial Number"
        } else {
            return null
        }
    }

        fun individualItemToJsonObject(): JsonObject {
            val jsonObject = JsonObject()

            jsonObject.addProperty("name", name)
            jsonObject.addProperty("serial_number", serialNumber)
            jsonObject.addProperty("initial_quantity", initialQuantity)
            jsonObject.addProperty("manufacture", manufacture)
            jsonObject.addProperty("supplier", supplier)
            jsonObject.addProperty("expiration_date", expirationDate!!.convertDateToIso())
            jsonObject.addProperty("purchase_date", purchaseDate!!.convertDateToIso())
            jsonObject.addProperty("initial_cost", initialCost)
            jsonObject.addProperty("facility", facility)
            jsonObject.addProperty("location", location)
            jsonObject.addProperty("life_expectancy", lifeExpectancy)
            jsonObject.addProperty("cost_at_replacement", costAtReplacement)
            jsonObject.addProperty("salvage_date", salvageDate!!.convertDateToIso())
            jsonObject.addProperty("manufacturer_serial_number", manufacturerSerialNumber)
            jsonObject.addProperty("type", type)
            jsonObject.addProperty("active_status", activeStatus)

            return jsonObject
        }
        fun individualItemToJsonObjectForUpdate(): JsonObject {
            val jsonObject = JsonObject()

            jsonObject.addProperty("name", name)
            jsonObject.addProperty("serial_number", serialNumber)
            jsonObject.addProperty("initial_quantity", initialQuantity)
            jsonObject.addProperty("manufacture", manufacture)
            jsonObject.addProperty("supplier", supplier)
            jsonObject.addProperty("expiration_date", expirationDate!!.convertDateToIso())
            jsonObject.addProperty("purchase_date", purchaseDate!!.convertDateToIso())
            jsonObject.addProperty("initial_cost", initialCost)
            jsonObject.addProperty("facility", facility)
            jsonObject.addProperty("location", location)
            jsonObject.addProperty("life_expectancy", lifeExpectancy)
            jsonObject.addProperty("cost_at_replacement", costAtReplacement)
            jsonObject.addProperty("salvage_date", salvageDate!!.convertDateToIso())
            jsonObject.addProperty("manufacturer_serial_number", manufacturerSerialNumber)

            return jsonObject
        }
    }