package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.Address
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.AccountDataEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.AccountEntity

data class HolidayData(
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("account_id")
    var account_id: String? = null,
    @SerializedName("recurring")
    var recurring: String? = null,
    @SerializedName("date")
    var date: String? = null,
    @SerializedName("description")
    var description: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null,
    @SerializedName("created_at")
    var created_at: String? = null,
    @SerializedName("updated_at")
    var updated_at: String? = null
)
