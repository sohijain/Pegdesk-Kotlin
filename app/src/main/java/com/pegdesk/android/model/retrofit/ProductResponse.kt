package com.pegdesk.android.model.retrofit

import com.pegdesk.android.model.BaseResponse

data class ProductResponse(
    val products: List<Product>,
):BaseResponse()