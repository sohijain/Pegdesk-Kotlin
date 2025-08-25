package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.utils.JsonUtils

class CollectionSpecialistApiResponse  (
    @SerializedName("data") var data: ArrayList<CollectionSpecialistData> = arrayListOf()
): BaseResponse() {
    fun toItem(): CollectionSpecialistData {
        val string = JsonUtils.toJson(this)
        return JsonUtils.parseJson(string) as CollectionSpecialistData
    }
}