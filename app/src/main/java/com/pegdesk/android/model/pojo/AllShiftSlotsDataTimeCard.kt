package com.pegdesk.android.model.pojo

import com.pegdesk.android.model.BaseResponse

data class AllShiftSlotsDataTimeCard(
    val currentCount: Int,
    val currentPage: Int,
    val `data`: List<AllShiftSlotTimeCardData>,
    val limit: Int,
    val total: String,
    val totalPages: Int
):BaseResponse()