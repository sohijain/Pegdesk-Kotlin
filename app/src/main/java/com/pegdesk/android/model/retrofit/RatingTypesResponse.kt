package com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.RatingTypeItem

data class RatingTypesResponse(
    @field:SerializedName("rating_type")
    val ratingTypeList: List<RatingTypeItem>? = null,

    @field:SerializedName("count")
    val count: String? = null
) : BaseResponse()

