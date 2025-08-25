package com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.database.typeconverters.StringListTypeConverter
import org.json.JSONArray
import org.json.JSONObject

@Entity
data class QuoteEntity(
    @PrimaryKey
    val id: String,

    val submit_now: Boolean,
    val account_id: String,
    val total_sale: String,
    val description: String,
    val private_quote: Boolean,
    var inspection_id: String,
    val mode: String,
    var line_item_id: String,
    @TypeConverters(StringListTypeConverter::class) val quote_customer_ids: List<String>,  // Changed to List<String>
    val web_preference: Boolean
) {
    fun toRequestJSON(): JSONObject {
        val jsonObject = JSONObject()
        val quoteObject = JSONObject()
        quoteObject.put("submit_now", submit_now)
        quoteObject.put("account_id", account_id)
        quoteObject.put("total_sale", total_sale)
        quoteObject.put("description", description)
        quoteObject.put("private_quote", private_quote)
        quoteObject.put("inspection_id", inspection_id)
        quoteObject.put("mode", mode)
        quoteObject.put("line_item_id", line_item_id)

        val customerIdArray = JSONArray()
        quote_customer_ids.forEach {
            customerIdArray.put(it)
        }
        quoteObject.put("quote_customer_ids", customerIdArray)

        jsonObject.put("quote", quoteObject)
        jsonObject.put("web_preference", web_preference)

        return jsonObject
    }

    companion object {
        fun fromRequestJSON(jsonObject: JSONObject): QuoteEntity {

            val quoteObject: JSONObject = jsonObject.getJSONObject("quote")
            val customerIdList = arrayListOf<String>()
            val customerIdArray = quoteObject.getJSONArray("quote_customer_ids")

            for (i in 0 until customerIdArray.length()) {
                val item = customerIdArray.getString(i)
                customerIdList.add(item)
            }
            val quoteEntity = QuoteEntity(
                PegDeskApp.getLocalID(),
                quoteObject.getBoolean("submit_now"),
                quoteObject.getString("account_id"),
                quoteObject.getString("total_sale"),
                quoteObject.getString("description"),
                quoteObject.getBoolean("private_quote"),
                quoteObject.getString("inspection_id"),
                quoteObject.getString("mode"),
                quoteObject.getString("line_item_id"),
                customerIdList,
                jsonObject.getBoolean("web_preference")
            )

            return quoteEntity
        }
    }
}