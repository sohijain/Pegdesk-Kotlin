package com.pegdesk.android.model.retrofit

import com.pegdesk.android.model.BaseResponse

data class CrownStatusResponse(
    val owner_status: Boolean,
):BaseResponse()