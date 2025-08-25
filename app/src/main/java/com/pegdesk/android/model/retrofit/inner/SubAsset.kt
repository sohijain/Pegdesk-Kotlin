package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.Attachments
import com.pegdesk.android.repository.com.pegdesk.android.enums.EnumSubAssetStatus

data class SubAsset(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("sku_detail") val skuDetail: String?,
    @SerializedName("service_date") val serviceDate: String,
    @SerializedName("status") val status: String,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("inventory_product_id") val inventoryProductId: String,
    @SerializedName("location_id") val locationId: Int?,
    @SerializedName("attachments") val attachments: List<Attachments>
)
