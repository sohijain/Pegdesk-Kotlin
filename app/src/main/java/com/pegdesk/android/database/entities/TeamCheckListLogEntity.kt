package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.JsonObject
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.model.retrofit.inner.*
import org.json.JSONObject

@Entity
data class TeamCheckListLogEntity(
    @PrimaryKey
    val id: String,

    var user_id: String?,

    val manager_id: String?,

    val tc_issued: Int?,

    val tc_returned: Int?,
    val returned: Double?,

    var active_status: String?,

    val created_at: String,

    val updated_at: String,

    var is_sync: Boolean,

/*
    val timezone: String
*/

){
    fun toRequestJson(): JSONObject {
        val jsonObject = JSONObject()
        jsonObject.put("manager_id",manager_id)
        jsonObject.put("tc_issued",tc_issued)
        jsonObject.put("tc_returned",tc_returned)
        jsonObject.put("returned",returned)
        return jsonObject
    }
}