package com.pegdesk.android.model.deserializer

import android.text.TextUtils
import com.google.gson.Gson
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.pegdesk.android.model.retrofit.inner.Category
import com.pegdesk.android.model.retrofit.inner.TicketItem
import java.lang.reflect.Type


class TicketItemDeserializer: JsonDeserializer<TicketItem> {
    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?
    ): TicketItem {
        val ticketItem: TicketItem = Gson().fromJson(json, TicketItem::class.java)
        val jsonObject = json!!.asJsonObject

       if (jsonObject.has("category")) {
            val elem = jsonObject.get("category")
            if (elem != null && !elem.isJsonNull) {
                val valuesString = elem.toString()
                if (!TextUtils.isEmpty(valuesString)) {
                   if(valuesString.startsWith("{")){
                       ticketItem.categoryItem = Gson().fromJson(valuesString, Category::class.java)
                   }
                }
            }
        }
        return ticketItem
    }
}