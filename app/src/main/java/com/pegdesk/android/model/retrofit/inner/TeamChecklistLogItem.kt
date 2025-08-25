package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.convertToUtcTzFormat
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamCheckListLogEntity
import java.util.Date

data class TeamChecklistLogItem(
    var managerId: String ="",
    var tcIssued: Int=0,
    var tcReturned: Int=0,
    var percentageReturned: String
){
    fun toRequestJson() :JsonObject{

            val itemObject = JsonObject()
            itemObject.addProperty("manager_id", managerId)
            itemObject.addProperty("tc_issued", tcIssued)
            itemObject.addProperty("tc_returned", tcReturned)
            itemObject.addProperty("returned", percentageReturned)

        return itemObject
    }

    fun toEntity(): TeamCheckListLogEntity {
        return TeamCheckListLogEntity(
            PegDeskApp.getLocalID(),
            null,
            managerId,
            tcIssued,
            tcReturned,
            percentageReturned.trim().replace("%","").toDoubleOrNull(),
            "active",
            Date().convertToUtcTzFormat(),
            Date().convertToUtcTzFormat(),
            false
        )
    }
}