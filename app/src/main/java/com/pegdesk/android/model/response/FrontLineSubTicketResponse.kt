package com.pegdesk.android.model.response

import com.pegdesk.android.model.BaseResponse

data class FrontLineSubTicketResponse(
    val currentCount: Int,
    val currentPage: Int,
    val `data`: List<FrontLineSubTaskItem>,
    val dataIds: List<Any>,
    val limit: Int,
    val total: String,
    val totalPages: Int
):BaseResponse()