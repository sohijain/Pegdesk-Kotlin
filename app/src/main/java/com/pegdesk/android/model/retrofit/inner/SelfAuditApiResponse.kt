package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.utils.JsonUtils

class SelfAuditApiResponse (
    @SerializedName("total") val total: String,
    @SerializedName("totalPages") val totalPages: Int,
    @SerializedName("currentCount") val currentCount: Int,
    @SerializedName("currentPage") val currentPage: Int,
    @SerializedName("limit") val limit: Int,
    @SerializedName("data") var data: ArrayList<SelfAuditData> = arrayListOf()
): BaseResponse() {
    fun toItem(): SelfAuditData {
        val string = JsonUtils.toJson(this)
        return JsonUtils.parseJson(string) as SelfAuditData
    }
}