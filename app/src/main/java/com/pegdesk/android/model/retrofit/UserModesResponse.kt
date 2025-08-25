package com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.UserMode

data class UserModesResponse(

    @field:SerializedName("users")
    val usersItems: List<UserMode>? = null
) : BaseResponse()

