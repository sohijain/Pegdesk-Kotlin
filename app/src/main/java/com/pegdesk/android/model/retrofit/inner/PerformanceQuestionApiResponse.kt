package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.utils.JsonUtils

class PerformanceQuestionApiResponse(
    @SerializedName("data") var data: ArrayList<PerformanceAuditData> = arrayListOf()
) : BaseResponse() {
    fun toItem(): PerformanceAuditData {
        val string = JsonUtils.toJson(this)
        return JsonUtils.parseJson(string) as PerformanceAuditData
    }
}

class PerformanceApiResponse(
    @SerializedName("total") val total: String?,
    @SerializedName("totalPages") val totalPages: Int,
    @SerializedName("currentCount") val currentCount: Int,
    @SerializedName("currentPage") val currentPage: Int,
    @SerializedName("limit") val limit: Int,
    @SerializedName("data") var data: ArrayList<PerformanceAuditorData>
) : BaseResponse() {
    fun toItem(): PerformanceAuditorData {
        val string = JsonUtils.toJson(this)
        return JsonUtils.parseJson(string) as PerformanceAuditorData
    }
}

    class PerformanceApiResponseOne(
        @SerializedName("data") var data: PerformanceAuditGetOneDataClass? = null    ) : BaseResponse() {
        fun toItem(): PerformanceAuditGetOneDataClass {
            val string = JsonUtils.toJson(this)
            return JsonUtils.parseJson(string) as PerformanceAuditGetOneDataClass
        }
    }
