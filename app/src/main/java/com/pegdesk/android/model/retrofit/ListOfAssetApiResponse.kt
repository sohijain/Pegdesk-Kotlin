package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.ListOfAssetData
import com.pegdesk.android.utils.JsonUtils

class ListOfAssetApiResponse (
    @SerializedName("count") val count: String,
    @SerializedName("pages") val pages: Int,
    @SerializedName("no_of_rows") val noOfRows: Int,
    @SerializedName("products") var products: ArrayList<ListOfAssetData> = arrayListOf()
) : BaseResponse() {
    fun toItem(): ListOfAssetData {
        val string = JsonUtils.toJson(this)
        return JsonUtils.parseJson(string) as ListOfAssetData
    }
}