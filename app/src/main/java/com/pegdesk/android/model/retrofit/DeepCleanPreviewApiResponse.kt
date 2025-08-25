package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanPreviewData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanUpdateTicketsData
import com.pegdesk.android.utils.JsonUtils

class DeepCleanPreviewApiResponse(
    @SerializedName("data") var data: List<DeepCleanPreviewData> = arrayListOf()
) : BaseResponse() {
    fun toItem(): DeepCleanPreviewData {
        val string = JsonUtils.toJson(this)
        return JsonUtils.parseJson(string) as DeepCleanPreviewData
    }
}