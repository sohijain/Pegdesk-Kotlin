package com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class Deficiencies(
    @SerializedName("id"            ) var id           : Int?    = null,
    @SerializedName("title"         ) var title        : String? = null,
    @SerializedName("active_status" ) var activeStatus : String? = null,
    @SerializedName("created_at"    ) var createdAt    : String? = null,
    @SerializedName("updated_at"    ) var updatedAt    : String? = null
)
