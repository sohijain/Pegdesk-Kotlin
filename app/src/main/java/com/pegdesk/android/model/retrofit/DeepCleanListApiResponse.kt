package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanChartListData
import com.pegdesk.android.utils.JsonUtils

data class DeepCleanListApiResponse(
    @SerializedName("count") var count: String? = null,
    @SerializedName("pages") var pages: String? = null,
    @SerializedName("no_of_rows") var no_of_rows: String? = null,
    @SerializedName("scheduleTickets") var data: ArrayList<DeepCleanChartListData> = arrayListOf()
): BaseResponse() {
    fun toItem(): DeepCleanChartListData {
        val string = JsonUtils.toJson(this)
        return JsonUtils.parseJson(string) as DeepCleanChartListData
    }
}