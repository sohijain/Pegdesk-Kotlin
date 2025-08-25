package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.convertToUtcTzFormat
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamCheckListLogEntity
import java.util.*
import kotlin.collections.ArrayList

data class ChecklistData(
    val data:ArrayList<TeamCheckListDataCome>
)

data class TeamCheckListDataCome(
    @SerializedName("manager_id") val managerId: String,
    @SerializedName("tc_issued") val tcIssued: Int,
    @SerializedName("tc_returned") val tcReturned: Int,
    @SerializedName("returned") val returned: Double,
) {
    fun toEntity(): TeamCheckListLogEntity {
        // Create a new instance of TeamCheckListLogEntity and populate its fields
        return TeamCheckListLogEntity(
            PegDeskApp.getLocalID(), "", managerId, tcIssued,
            tcReturned,
            returned, "", Date().convertToUtcTzFormat(), Date().convertToUtcTzFormat(), true
        )
    }
}
