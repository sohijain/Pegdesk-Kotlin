package com.pegdesk.android.model.response

data class ResetPasswordResponse(
    val error: Error,
    val success: Boolean
) {
    data class Error(
        val code: Int,
        val message: String
    )
}