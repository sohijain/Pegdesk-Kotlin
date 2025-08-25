package com.pegdesk.android.model.response

data class LogBookErrorResponse(
    val error: Error,
    val success: String
) {
    data class Error(
        val code: Int,
        val message: String
    )
}