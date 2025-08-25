package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.JsonObject
import com.pegdesk.android.PegDeskApp
import org.json.JSONObject
import java.util.Date

@Entity
data class TrainingLogListEntity(
    @PrimaryKey
    var id: String,
    var instructor: String?,
    var location: String?,
    var title: String?,
    var date: String?,
    var verification_number: String?,
    var is_sync: Boolean,
    var created_at: String,
    var updated_at: String,
)
{

    fun toRequestJson(): JSONObject {
        val jsonObject = JSONObject()
        jsonObject.put("instructor",instructor)
        jsonObject.put("location",location)
        jsonObject.put("title",title)
        jsonObject.put("date",date)
        jsonObject.put("verification_code",verification_number)
        return jsonObject
    }
}

