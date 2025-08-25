package com.pegdesk.android.model.response


data class UserDetails(
    val email: String,
    val password: String,
    val device: DeviceDetails
)

data class DeviceDetails(
    var push_token: String?= null,
    var platform: String?= null
)