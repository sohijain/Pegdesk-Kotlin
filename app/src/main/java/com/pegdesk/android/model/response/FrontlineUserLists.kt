package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class FrontlineUserLists(

    @SerializedName("id")
    var id: Int? = null,

    @SerializedName("role")
    var role: String? = null,

    @SerializedName("email")
    var email: String? = null,

    @SerializedName("first_name")
    var first_name: String? = null,

    @SerializedName("last_name")
    var last_name: String? = null,

    @SerializedName("active_status")
    var active_status: String? = null
)