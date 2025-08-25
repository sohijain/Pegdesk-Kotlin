package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SubAssetViewLogData
import com.pegdesk.android.utils.JsonUtils

data class SubAssetViewLogApiResponse(
    @SerializedName("count") val count: String,
    @SerializedName("pages") val pages: Int,
    @SerializedName("no_of_rows") val numberOfRows: Int,
    @SerializedName("assets") val assets: List<SubAssetViewLogData>? = null
) : BaseResponse() {
    fun toItem(): SubAssetViewLogData {
        val string = JsonUtils.toJson(this)
        return JsonUtils.parseJson(string) as SubAssetViewLogData
    }
}