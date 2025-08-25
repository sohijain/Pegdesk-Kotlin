package com.pegdesk.android.model.response

import com.pegdesk.android.model.BaseResponse

data class CreateTimeCardCorrectionResponse(
    val `data`: TimeCardCorrectionData,
):BaseResponse()