package com.pegdesk.android.model.response

import com.pegdesk.android.model.BaseResponse

data class ItemsResponse(
    val products: List<Product>,
):BaseResponse()

