package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.database.entities.CategoryEntity
import com.pegdesk.android.database.entities.TicketEntity
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.response.EscalationTicketDetails
import com.pegdesk.android.model.response.Manager
import com.pegdesk.android.model.response.PegassureFeedback
import com.pegdesk.android.model.retrofit.inner.*
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamCheckListLogEntity
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistLogData
import com.pegdesk.android.utils.JsonUtils

data class TeamChecklistLogApiResponse(
    @SerializedName("total"        ) var total        : String?         = null,
    @SerializedName("totalPages"   ) var totalPages   : Int?            = null,
    @SerializedName("currentCount" ) var currentCount : Int?            = null,
    @SerializedName("currentPage"  ) var currentPage  : Int?            = null,
    @SerializedName("limit"        ) var limit        : Int?            = null,
    @SerializedName("data"         ) var data         : List<TeamChecklistLogData>? = null
):BaseResponse()





