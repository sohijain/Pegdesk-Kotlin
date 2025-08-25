package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.retrofit.Attachment
import com.pegdesk.android.model.retrofit.PhotoUrls

data class ListOfAssetData(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("sku_detail") val skuDetail: String,
    @SerializedName("supplier") val supplier: String,
    @SerializedName("manufacture") val manufacture: String,
    @SerializedName("type") val type: String,
    @SerializedName("expiration_date") val expirationDate: String,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("manufacturer_serial_number") val manufacturerSerialNumber: String?,
    @SerializedName("purchase_date") val purchaseDate: String?,
    @SerializedName("initial_cost") val initialCost: String,
    @SerializedName("facility") val facility: String?,
    @SerializedName("location") val location: String?,
    @SerializedName("life_expectancy") val lifeExpectancy: String?,
    @SerializedName("cost_at_replacement") val costAtReplacement: Long,
    @SerializedName("salvage_date") val salvageDate: String?,
    @SerializedName("serial_number") val serialNumber: String?,
    @SerializedName("item") val item: InventoryItemAsset,
    @SerializedName("attachments") val attachments:  List<Attachment>
)

data class InventoryItemAsset(
    @SerializedName("id") val id: Int,
    @SerializedName("inventory_product_id") val inventoryProductId: String,
    @SerializedName("initial_quantity") val initialQuantity: Int,
    @SerializedName("current_quantity") val currentQuantity: Int,
    @SerializedName("cost_of_replacement") val costOfReplacement: Double,
    @SerializedName("status") val status: List<StatusAsset>
)

data class StatusAsset(
    @SerializedName("comments") val comments: String?,
    @SerializedName("quantity") val quantity: Int,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("entity_id") val entityId: String,
    @SerializedName("entity_type") val entityType: String,
    @SerializedName("user_id") val userId: String,
    @SerializedName("account_id") val accountId: String?,
    @SerializedName("inventory_ticket_id") val inventoryTicketId: String?,
    @SerializedName("user") val user: UserAsset,
    @SerializedName("ticket") val ticket: TicketAsset,
    @SerializedName("account") val account: AccountAsset
)

data class UserAsset(
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String,
    @SerializedName("email") val email: String,
    @SerializedName("id") val id: String,
    @SerializedName("account_timezone") val accountTimezone: String,
    @SerializedName("photo_urls") val photoUrls: PhotoUrls
)

data class TicketAsset(
    @SerializedName("id") val id: Int
)

data class AccountAsset(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("company_associated") val companyAssociated: Boolean,
    @SerializedName("generic_url") val genericUrl: String,
    @SerializedName("photo_urls") val photoUrls: PhotoUrls
)
