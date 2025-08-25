package com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class Position(
    @SerializedName("id") var id: String? = null,
    @SerializedName("name") var name: String? = null,
    @SerializedName("active_status") var activeStatus: String? = null,
    @SerializedName("created_at") var createdAt: String? = null,
    @SerializedName("updated_at") var updatedAt: String? = null,
    @SerializedName("hide") var hide: Boolean? = null
)
