package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamCheckListData
import com.pegdesk.android.utils.JsonUtils
import java.util.Date

data class TeamChecklistResponse(
    @SerializedName("total"        ) var total        : String?         = null,
    @SerializedName("totalPages"   ) var totalPages   : Int?            = null,
    @SerializedName("currentCount" ) var currentCount : Int?            = null,
    @SerializedName("currentPage"  ) var currentPage  : Int?            = null,
    @SerializedName("limit"        ) var limit        : Int?            = null,
    @SerializedName("data") var data: ArrayList<TeamCheckListData> = arrayListOf()

) : BaseResponse() {
    fun toItem(): TeamCheckListArrayListData {
        val string = JsonUtils.toJson(this)
        return JsonUtils.parseJson(string) as TeamCheckListArrayListData
    }
}

class TeamCheckListArrayListData{
    @SerializedName("id") var id: Int ?= null
    @SerializedName("user_id") var user_id: String ?= null
    @SerializedName("account_id") var account_id: String ?= null
    @SerializedName("employee_id") var employee_id: String ?= null
    @SerializedName("conducted_by") var conducted_by: String ?= null
    @SerializedName("date") var date: Date ?= null
    @SerializedName("specialist") var specialist: String ?= null
    @SerializedName("comments") var comments: String ?= null
    @SerializedName("score") var score: Int ?= null
    @SerializedName("score_of") var score_of: Int ?= null
    @SerializedName("percentage") var percentage: Int ?= null
    @SerializedName("goal") var goal: String ?= null
    @SerializedName("location") var location: String ?= null
    @SerializedName("active_status") var active_status: String ?= null
    @SerializedName("created_at") var created_at: Boolean ?= null
    @SerializedName("updated_at") var updated_at: Boolean ?= null
}