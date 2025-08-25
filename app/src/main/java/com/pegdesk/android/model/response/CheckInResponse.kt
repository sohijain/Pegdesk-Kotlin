package com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse

data class CheckInResponse(
    @SerializedName("ticket")
    var ticket  : Ticket?  = Ticket()
):BaseResponse()