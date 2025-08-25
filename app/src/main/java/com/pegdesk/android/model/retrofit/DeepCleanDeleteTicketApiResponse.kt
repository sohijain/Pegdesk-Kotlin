package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanChartTicketsData
import com.pegdesk.android.utils.JsonUtils

class DeepCleanDeleteTicketApiResponse (
    @SerializedName("count") var count: String? = null,
    @SerializedName("pages") var pages: String? = null,
    @SerializedName("no_of_rows") var no_of_rows: String? = null,
    @SerializedName("tickets") var data: ArrayList<DeepCleanChartTicketsData> = arrayListOf()
): BaseResponse() {
    fun toItem(): DeepCleanChartTicketsData {
        val string = JsonUtils.toJson(this)
        return JsonUtils.parseJson(string) as DeepCleanChartTicketsData
    }
}