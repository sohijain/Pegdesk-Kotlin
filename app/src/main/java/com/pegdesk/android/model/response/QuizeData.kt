package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class QuizeData(

    @SerializedName("id")
    val id: Int?,
    @SerializedName("title")
    val title: String?= null,
    @SerializedName("about")
    val about: String?= null,
    @SerializedName("category")
    val category: String?= null,
    @SerializedName("created_at")
    val created_at: String?= null,
    @SerializedName("updated_at")
    val updated_at: String?= null,
    @SerializedName("type")
    val type: String?= null
)