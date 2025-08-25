package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.convertDateToTZFormat
import com.pegdesk.android.convertToUtcTzFormat
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.response.Manager
import com.pegdesk.android.model.retrofit.inner.*
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamCheckListLogEntity
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistLogData
import com.pegdesk.android.utils.JsonUtils
import java.util.Date

data class TeamChecklistLogResponse(

  //  @SerializedName("success") var success: Boolean? = null,
    @SerializedName("data") var data: ArrayList<TeamChecklistLogData> = arrayListOf()
) : BaseResponse() {
    fun toItem(): TeamCheckArrayListData {
        val string = JsonUtils.toJson(this)
        return JsonUtils.parseJson(string) as TeamCheckArrayListData
    }
}

class   TeamCheckArrayListData {
    @SerializedName("id")
    var id: Int? = null
    @SerializedName("user_id")
    var userId: String? = null
    @SerializedName("manager_id")
    var managerId: String? = null
    @SerializedName("tc_issued")
    var tcIssued: Int? = null
    @SerializedName("tc_returned")
    var tcReturned: Int? = null
    @SerializedName("returned")
    var returned: Double? = null
    @SerializedName("active_status")
    var activeStatus: String? = null
    @SerializedName("created_at")
    var createdAt: String? = null
    @SerializedName("updated_at")
    var updatedAt: String? = null
    @SerializedName("manager")
    var manager: Manager? = null
    @SerializedName("user")
    var user: User? = null

    fun toEntity(): TeamCheckListLogEntity {
        return TeamCheckListLogEntity(
            id.toString(),
            userId,
            managerId,
            tcIssued,
            tcReturned,
            returned,
            activeStatus,
            createdAt ?: Date().convertToUtcTzFormat(),
            updatedAt ?: Date().convertToUtcTzFormat(),
            true
        )
    }

}

class User {

    @SerializedName("id")
    var id: String? = null
    @SerializedName("first_name")
    var firstName: String? = null
    @SerializedName("last_name")
    var lastName: String? = null
    @SerializedName("email")
    var email: String? = null
    @SerializedName("photo_urls")
    var photoUrls: PhotoUrls? = null
}
