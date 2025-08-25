package com.pegdesk.android.model.retrofit

import com.pegdesk.android.model.BaseResponse

data class FrontLineUpdateLeaveResponse(
    val currentCount: Int,
    val currentPage: Int,
    val `data`: List<FrontLineLeaveUpdateData>,
    val limit: Int,
    val total: String,
    val totalPages: Int
):BaseResponse()