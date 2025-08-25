package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName

data class Deficiency(
    @field:SerializedName("id")
    val id: Int? = null,

    @field:SerializedName("title")
    val title: String? = null,

    @field:SerializedName("active_status")
    val activeStatus: String? = null,

    @field:SerializedName("created_at")
    val createdAt: String? = null,

    @field:SerializedName("updated_at")
    val updatedAt: String? = null,
)
