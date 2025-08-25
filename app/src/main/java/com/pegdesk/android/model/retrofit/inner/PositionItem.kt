package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName

data class PositionItem(
    @field:SerializedName("active_status")
    val activeStatus: String,
    @field:SerializedName("created_at")
    val createdAt: String,
    @field:SerializedName("id")
    val id: String,
    @field:SerializedName("name")
    val name: String,
    @field:SerializedName("updated_at")
    val updatedAt: String
)