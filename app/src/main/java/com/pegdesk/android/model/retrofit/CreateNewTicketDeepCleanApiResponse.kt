package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateNewTicketDeepCleanData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistLogData
import com.pegdesk.android.utils.JsonUtils
class CreateNewTicketDeepCleanApiResponse(
    @SerializedName("scheduleTicket") var data: CreateNewTicketDeepCleanData
) : BaseResponse() {
    fun toItem(): CreateNewTicketDeepCleanData {
        val string = JsonUtils.toJson(this)
        return JsonUtils.parseJson(string) as CreateNewTicketDeepCleanData
    }
}