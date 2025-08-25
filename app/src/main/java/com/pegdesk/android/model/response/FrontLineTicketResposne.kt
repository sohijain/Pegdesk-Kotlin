package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.pegdesk.android.model.BaseResponse

data class FrontLineTicketResposne(val currentCount: Int,
                                   val currentPage: Int,
                                   val `data`: List<PayrollFrontLineData>,
                                   val dataIds: List<Any>,
                                   val limit: Int,
                                   val total: String,
                                   val totalPages: Int
): BaseResponse()
