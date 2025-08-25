package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateNewTicketDeepCleanData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanUpdateTicketsData
import com.pegdesk.android.utils.JsonUtils

class UpdateNewTicketDeepCleanApiResponse (
    @SerializedName("data") var data: List<DeepCleanUpdateTicketsData> = arrayListOf()
) : BaseResponse() {
    fun toItem(): DeepCleanUpdateTicketsData {
        val string = JsonUtils.toJson(this)
        return JsonUtils.parseJson(string) as DeepCleanUpdateTicketsData
    }
}