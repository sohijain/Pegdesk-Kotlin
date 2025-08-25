package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class ReturnNewItems(

    @SerializedName("id"                  ) var id                : Int?     = null,
    @SerializedName("quantity"            ) var quantity          : Int?     = null,
    @SerializedName("is_authorized"       ) var isAuthorized      : Boolean? = null,
    @SerializedName("new_item"            ) var newItem           : String?  = null,
    @SerializedName("inventory_ticket_id" ) var inventoryTicketId : String?  = null
)
