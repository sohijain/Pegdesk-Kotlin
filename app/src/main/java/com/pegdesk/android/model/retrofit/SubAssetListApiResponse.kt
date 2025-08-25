package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SubAsset
import com.pegdesk.android.utils.JsonUtils

data class SubAssetListApiResponse(
    @SerializedName("count") val count: String,
    @SerializedName("pages") val pages: Int,
    @SerializedName("no_of_rows") val numberOfRows: Int,
    @SerializedName("subAssets") val subAssets: List<SubAsset>? = null
): BaseResponse()
{
    fun toItem(): SubAsset {
        val string = JsonUtils.toJson(this)
        return JsonUtils.parseJson(string) as SubAsset
    }
}
