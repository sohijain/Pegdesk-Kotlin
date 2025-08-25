package com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.SubProduct

data class AssetResposne(
    @SerializedName("subProduct" ) var subProduct : SubProduct? = SubProduct()):BaseResponse()