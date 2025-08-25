package com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse

data class Items(
    val current_quantity: Int,
    val initial_quantity: Int,
    val inventory_product_id: String,
    @SerializedName("id"                          ) var id                      : Int?    = null,
    @SerializedName("name"                        ) var name                    : String? = null,
    @SerializedName("sku_detail"                  ) var skuDetail               : String? = null,
    @SerializedName("supplier"                    ) var supplier                : String? = null,
    @SerializedName("manufacture"                 ) var manufacture             : String? = null,
    @SerializedName("type"                        ) var type                    : String? = null,
    @SerializedName("expiration_date"             ) var expirationDate          : String? = null,
    @SerializedName("active_status"               ) var activeStatus            : String? = null,
    @SerializedName("created_at"                  ) var createdAt               : String? = null,
    @SerializedName("updated_at"                  ) var updatedAt               : String? = null,
    @SerializedName("quantity"                    ) var quantity                : Int?    = null,
    @SerializedName("_pivot_id"                   ) var PivotId                 : Int?    = null,
    @SerializedName("_pivot_inventory_ticket_id"  ) var PivotInventoryTicketId  : String? = null,
    @SerializedName("_pivot_inventory_product_id" ) var PivotInventoryProductId : String? = null
):BaseResponse()