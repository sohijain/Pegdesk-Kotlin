package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse

data class AllScheuduleResponse(
    @SerializedName("total") var total: String? = null,
    @SerializedName("totalPages") var totalPages: Int? = null,
    @SerializedName("currentCount") var currentCount: Int? = null,
    @SerializedName("currentPage") var currentPage: Int? = null,
    @SerializedName("limit") var limit: Int? = null,
    @SerializedName("data") var data: ArrayList<Datas> = arrayListOf()
) : BaseResponse()
