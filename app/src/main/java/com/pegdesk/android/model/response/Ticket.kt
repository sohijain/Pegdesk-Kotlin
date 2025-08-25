package com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class Ticket(

    @SerializedName("id"         ) var id        : Int?     = null,
    @SerializedName("created_at" ) var createdAt : String?  = null,
    @SerializedName("updated_at" ) var updatedAt : String?  = null,
    @SerializedName("name"       ) var name      : String?  = null,
    @SerializedName("account_id" ) var accountId : String?  = null,
    @SerializedName("asset_id"   ) var assetId   : Int?     = null,
    @SerializedName("account"    ) var account   : Account? = Account()
)