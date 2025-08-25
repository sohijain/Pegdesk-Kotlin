package com.pegdesk.android.model.response

import com.pegdesk.android.model.BaseResponse

data class ShiftDetailsResponse(
    val `data`: List<ShiftDetailsData>,
):BaseResponse()