package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName


data class SkilsData (
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("name")
    var name: String?= null,
    @SerializedName("description")
    var description: String?= null
)