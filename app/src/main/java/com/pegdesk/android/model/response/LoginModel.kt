package com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class LoginModel(
    val success: Boolean,
    val mfa_required: Boolean,
    val user: User,

@SerializedName("message")
    val message : String,
@SerializedName("code")
    val code : Int
)