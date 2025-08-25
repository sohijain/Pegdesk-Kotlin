package com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class LoginData(

    @SerializedName("success") val success : Boolean,
    @SerializedName("message") val message : String,
    @SerializedName("code") val code : Int,
    val loginModel: LoginModel

)
