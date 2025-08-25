package com.pegdesk.android.model

import com.google.gson.annotations.SerializedName

open class BaseResponse(){
    @field:SerializedName("success")
    val success: Boolean = false
    @field:SerializedName("message")
    val message: String? = null
    @field:SerializedName("code")
    val code: String? = null
}
