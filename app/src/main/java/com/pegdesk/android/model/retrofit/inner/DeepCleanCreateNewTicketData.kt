package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.JsonObject

data class DeepCleanCreateNewTicketData(
    val id: String
)

data class CreateNewTicketDeepCleanRequestData(
    val reminderType: String,
    val selectedHours: String,
    val reminderNotes: String
) {
    fun individualItemToJsonObject(): JsonObject {
        val itemObject = JsonObject()
        itemObject.addProperty("start_at", 1)
        itemObject.addProperty("note", reminderNotes)
        itemObject.addProperty("sort", 1)
        itemObject.addProperty("option", reminderType)

        //itemObject.add("lineItems", lineItemArray)

        return itemObject
    }
}