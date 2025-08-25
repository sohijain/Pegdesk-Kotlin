package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse

data class FrontlLineSubTicketResponse(
    @SerializedName("data")
    var data :SubTicketDetailsData? =SubTicketDetailsData()
):BaseResponse()
