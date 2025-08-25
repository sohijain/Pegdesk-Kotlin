package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.PayrollFrontlineUserLists
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ShiftListsData

data class FrontLineUserFilterResponse(

    @field:SerializedName("users_count")
    val total: String? = null,

    @field:SerializedName("frontlines")
    val frontlineUserData: List<PayrollFrontlineUserLists>? = null,

    ) : BaseResponse()