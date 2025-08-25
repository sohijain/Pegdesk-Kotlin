package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamCheckListSupervisorData
import com.pegdesk.android.utils.JsonUtils
import java.util.Date

data class TeamCheckListSupervisorResponse(
    @SerializedName("total"        ) var total        : String?         = null,
    @SerializedName("totalPages"   ) var totalPages   : Int?            = null,
    @SerializedName("currentCount" ) var currentCount : Int?            = null,
    @SerializedName("currentPage"  ) var currentPage  : Int?            = null,
    @SerializedName("limit"        ) var limit        : Int?            = null,
    @SerializedName("data") var data: ArrayList<TeamCheckListSupervisorData> = arrayListOf()
): BaseResponse()
