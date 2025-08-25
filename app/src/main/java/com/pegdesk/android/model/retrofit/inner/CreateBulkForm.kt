package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.PhotoUrls

data class CreateBulkForm(
    @SerializedName("is_emergency")
    val isEmergency: Boolean,
    val items: List<Items>,
    val building: String,
    @SerializedName("account_id")
    val accountId: Int,
    @SerializedName("delivery_at")
    val deliveryAt: String,
    @SerializedName("location_id")
    val locationId: Int,
    @SerializedName("supervisor_id")
    val supervisorId: Int,
    @SerializedName("approver_id")
    val approverId: String,
    @SerializedName("creator_id")
    val creatorId: String
) {
    fun individualItemToJsonObject(): JsonObject {
        val mainObject = JsonObject()

        mainObject.addProperty("is_emergency", isEmergency)
        mainObject.addProperty(
            "building",
            building
        ) // Assuming you want to keep the JSON key similar to the example
        mainObject.addProperty("account_id", accountId)
        mainObject.addProperty("delivery_at", deliveryAt)
        mainObject.addProperty("location_id", locationId)
        mainObject.addProperty("supervisor_id", supervisorId)
        if(isEmergency)
        mainObject.addProperty("approver_id", approverId.toInt())
        mainObject.addProperty("creator_id", creatorId)

        val itemArray = JsonArray()
        for (item in items) {
            val itemObject = JsonObject()
            itemObject.addProperty("description", item.description)
            itemObject.addProperty("id", item.id)
            itemObject.addProperty("quantity", item.quantity)
            itemObject.addProperty("packaged", item.packaged)
            // Replace "shift_property" with the actual property name for each shift
            // Add other shift properties as needed
            itemArray.add(itemObject)
        }
        mainObject.add("items", itemArray)


        return mainObject
    }
}
data class Items(
    val description: String,
    val id: Int,
    val quantity: String,
    val packaged: String
)
