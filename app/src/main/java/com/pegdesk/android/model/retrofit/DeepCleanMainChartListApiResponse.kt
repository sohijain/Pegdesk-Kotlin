package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit


import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanMainChartListData
import com.pegdesk.android.utils.JsonUtils
class DeepCleanMainChartListApiResponse(
    @SerializedName("total") var count: String? = null,
    @SerializedName("totalPages") var pages: String? = null,
    @SerializedName("no_of_rows") var no_of_rows: String? = null,
    @SerializedName("data") var data: ArrayList<DeepCleanMainChartListData> = arrayListOf()
): BaseResponse() {
    fun toItem(): DeepCleanMainChartListData {
        val string = JsonUtils.toJson(this)
        return JsonUtils.parseJson(string) as DeepCleanMainChartListData
    }
}