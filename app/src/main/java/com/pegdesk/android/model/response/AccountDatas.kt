package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.Address
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.AccountDataEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.AccountEntity

data class AccountDatas(
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null,
    @SerializedName("account_number")
    var account_number: String? = null,
    @SerializedName("timezone")
    var timezone: String? = null,
    @SerializedName("name")
    var name: String? = null,
    @SerializedName("owner_user_id")
    var owner_user_id: String? = null,
    @SerializedName("address")
    var address: Address
)
