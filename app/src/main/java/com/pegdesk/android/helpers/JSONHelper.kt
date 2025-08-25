package com.pegdesk.android.repository.com.pegdesk.android.helpers

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import org.json.JSONArray
import org.json.JSONObject

object JSONHelper {

    fun removeFields(jsonObject: JsonObject, fieldsToRemove: List<String>) {
        val keysToRemove = mutableListOf<String>()

        for (entry in jsonObject.entrySet()) {
            val key = entry.key
            val value = entry.value

            if (fieldsToRemove.contains(key)) {
                keysToRemove.add(key)
            } else if (!value.isJsonObject && !value.isJsonArray && value.asString.startsWith("loc_") && key.endsWith(
                    "id"
                )
            ) {
                keysToRemove.add(key)
            } else {
                if (value.isJsonObject) {
                    removeFields(value.asJsonObject, fieldsToRemove)
                } else if (value.isJsonArray) {
                    removeFields(value.asJsonArray, fieldsToRemove)
                }
            }
        }

        for (key in keysToRemove) {
            jsonObject.remove(key)
        }
    }

    fun removeFields(jsonArray: JsonArray, fieldsToRemove: List<String>) {
        for (element in jsonArray) {
            if (element.isJsonObject) {
                removeFields(element.asJsonObject, fieldsToRemove)
            }
        }
    }
}