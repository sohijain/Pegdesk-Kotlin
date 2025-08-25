package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class CHICheckData(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("user_id")
    var user_id: String? = null,
    @SerializedName("account_id")
    var account_id: String? = null,
    @SerializedName("quarter")
    var quarter: String? = null,
    @SerializedName("year")
    var year: String? = null,
    @SerializedName("answer")
    var answer: String? = null,
    @SerializedName("status")
    var status: String? = null,
    @SerializedName("active")
    var active: String? = null,
    @SerializedName("created_at")
    var created_at: String? = null,
    @SerializedName("updated_at")
    var updated_at: String? = null

)