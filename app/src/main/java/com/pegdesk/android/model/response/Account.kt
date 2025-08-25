package com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class Account(
    @SerializedName("id"             ) var id            : String?  = null,
    @SerializedName("name"           ) var name          : String?  = null,
    @SerializedName("account_number" ) var accountNumber : String?  = null,
    @SerializedName("address"        ) var address       : Address? = Address(),
    @SerializedName("timezone"       ) var timezone      : String?  = null,
    @SerializedName("owner_user_id"       ) var owner_user_id      : String?  = null
)
