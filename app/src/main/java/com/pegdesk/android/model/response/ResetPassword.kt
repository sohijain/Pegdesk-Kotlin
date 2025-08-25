package com.pegdesk.android.model.response

data class ResetPassword(
    val user: User
) {
    data class User(
        val current_password: String,
        val password: String,
        val password_confirmation: String
    )
}