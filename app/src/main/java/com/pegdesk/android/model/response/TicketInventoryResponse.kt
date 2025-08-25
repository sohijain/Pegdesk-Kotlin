package com.pegdesk.android.model.response

import com.pegdesk.android.model.BaseResponse

data class TicketInventoryResponse(
    val ticket: InventoryTicketDetails
):BaseResponse()