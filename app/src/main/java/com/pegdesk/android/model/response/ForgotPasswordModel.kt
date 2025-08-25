package com.pegdesk.android.model.response

data class ForgotPasswordModel(
    val code: Int,
    val message: String,
    val success: Boolean
)