package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse

data class LocationResponse(
    @SerializedName("locations" ) var locations : ArrayList<Locations> = arrayListOf(),
    @SerializedName("count"     ) var count     : String?              = null
):BaseResponse()
