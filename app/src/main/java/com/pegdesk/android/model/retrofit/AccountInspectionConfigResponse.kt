package com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.InspectionFormItem

data class AccountInspectionConfigResponse(

    @field:SerializedName("count")
    val count: String? = null,

    @field:SerializedName("inspection_form")
    val inspectionForm: List<InspectionFormItem>? = null
) : BaseResponse()