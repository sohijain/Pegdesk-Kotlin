package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.Attachments

data class SubProduct(
    @SerializedName("id"                   ) var id                 : Int?                   = null,
    @SerializedName("name"                 ) var name               : String?                = null,
    @SerializedName("sku_detail"           ) var skuDetail          : String?                = null,
    @SerializedName("service_date"         ) var serviceDate        : String?                = null,
    @SerializedName("status"               ) var status             : String?                = null,
    @SerializedName("active_status"        ) var activeStatus       : String?                = null,
    @SerializedName("created_at"           ) var createdAt          : String?                = null,
    @SerializedName("updated_at"           ) var updatedAt          : String?                = null,
    @SerializedName("inventory_product_id" ) var inventoryProductId : String?                = null,
    @SerializedName("attachments"          ) var attachments        : ArrayList<Attachments> = arrayListOf()
)
