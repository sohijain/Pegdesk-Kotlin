package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName

data class LocationData (
    @SerializedName("id")  val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("user_id") val userId: String,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    val user: com.pegdesk.android.repository.com.pegdesk.android.model.response.UserData
)
