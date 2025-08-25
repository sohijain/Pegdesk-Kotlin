package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.utils.JsonUtils

data class RequestFormApiResponse(
    @SerializedName("total") val total: String,
    @SerializedName("totalPages") val totalPages: Int,
    @SerializedName("currentCount") val currentCount: Int,
    @SerializedName("currentPage") val currentPage: Int,
    @SerializedName("limit") val limit: Int,
    @SerializedName("data") var data: ArrayList<RequestFormData> = arrayListOf()
): BaseResponse() {
    fun toItem(): RequestFormData {
        val string = JsonUtils.toJson(this)
        return JsonUtils.parseJson(string) as RequestFormData
    }
}
