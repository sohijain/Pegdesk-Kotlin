package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse

data class ConfigurationResponse(
    @field:SerializedName("forceUpdate")
    val forceUpdate: Boolean? = null,
    @field:SerializedName("updateAvailable")
    val updateAvailable: Boolean? = null,
): BaseResponse()
