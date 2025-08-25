package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import android.util.Log
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.convertDateToUtcTZFormat
import com.pegdesk.android.model.response.PhotoUrls
import com.pegdesk.android.model.retrofit.inner.LastSync
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.model.retrofit.inner.fromEntityToUserItem
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.DailyKitLogSectionEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.DailyKittyEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.DailyKittyInventoryProductEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.DailyKitLogSectionswithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.DailyKittyListwithAllAttribute
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AccountData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AccountDatas
import com.pegdesk.android.repository.com.pegdesk.android.model.response.JobsData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.fromEntity
import java.util.*

data class DailyKittyData(
    @SerializedName("id") val id: String,
    @SerializedName("user_id") val userId: String,
    @SerializedName("location") var location: String,
    @SerializedName("shift_time") var shiftTime: String,
    @SerializedName("comments") var comments: String,
    @SerializedName("account_id") var account_id: String,
    @SerializedName("date") var date: String,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("user") val user: UserItem,
    @SerializedName("account") val accounts: AccountData,
    @SerializedName("daily_kit_log_sections") val dailyKitLogSections: DailyKitLogSections
) {
    fun toEntity(isSync: Boolean): DailyKittyListwithAllAttribute {

        val dailyKittyEntity = DailyKittyEntity(
            id,
            userId,
            location,
            shiftTime,
            comments,
            account_id,
            date,
            activeStatus,
            createdAt,
            updatedAt,
            isSync
        )


        return DailyKittyListwithAllAttribute(
            dailyKittyEntity,
            user?.toEntity(),
            accounts?.toEntity(),
            dailyKitLogSections.toEntityDailyKitLogSection()

        )

    }

}


data class DailyKitLogSections(
    @SerializedName("id") val id: String,
    @SerializedName("daily_kit_log_id") val dailyKitLogId: String,
    @SerializedName("specialist") var specialist: String?,
    @SerializedName("item_id") var itemId: String,
    @SerializedName("count") var count: String?,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("inventory_product")
    var inventoryProduct: InventoryProduct?

) {
    fun toEntity(): DailyKitLogSectionEntity {
        return DailyKitLogSectionEntity(
            id,
            dailyKitLogId,
            specialist,
            itemId,
            count,
            activeStatus,
            createdAt,
            updatedAt
        )
    }

    fun toEntityDailyKitLogSection():DailyKitLogSectionswithAllAttributes{
        val dailyKittyLogSectionEntity =DailyKitLogSectionEntity(
            id,dailyKitLogId,specialist,
            itemId,
            count,
            activeStatus,
            createdAt,
            updatedAt
        )

        val inventoryProductEntity = if(inventoryProduct!=null) DailyKittyInventoryProductEntity(
            inventoryProduct?.id.toString(),
            inventoryProduct?.name,
            inventoryProduct?.type,
            inventoryProduct?.activeStatus.toString(),
            inventoryProduct?.createdAt.toString(),
            inventoryProduct?.updatedAt.toString()
        ) else null


        return DailyKitLogSectionswithAllAttributes(dailyKittyLogSectionEntity,
            inventoryProductEntity)
    }
}

data class InventoryProduct(

    @SerializedName("id") var id: String,
    @SerializedName("name") var name: String?,
    @SerializedName("type") var type: String?,
    @SerializedName("active_status") var activeStatus: String,
    @SerializedName("created_at") var createdAt: String,
    @SerializedName("updated_at") var updatedAt: String,

    ) {
    fun toEntity(): DailyKittyInventoryProductEntity {
        return DailyKittyInventoryProductEntity(
            id, name, type, activeStatus, createdAt, updatedAt
        )
    }

}

fun DailyKittyInventoryProductEntity.fromEntity():InventoryProduct{
    return InventoryProduct(
        id, name, type, active_status, created_at, updates_at
    )
}

fun DailyKitLogSectionswithAllAttributes.fromEntity():DailyKitLogSections{
    return DailyKitLogSections(
        dailyKitLogSectionEntity.id,
        dailyKitLogSectionEntity.daily_kit_log_id,
        dailyKitLogSectionEntity.specialist,
        dailyKitLogSectionEntity.item_id?:"",
        dailyKitLogSectionEntity.count,
        dailyKitLogSectionEntity.active_status,
        dailyKitLogSectionEntity.created_at,
        dailyKitLogSectionEntity.updated_at,
        inventoryProductEntity?.fromEntity()
    )
}



fun DailyKittyListwithAllAttribute.fromEntity(): DailyKittyData {
    return DailyKittyData(
        dailyKittyEntity.id,
        dailyKittyEntity.user_id ?: "",
        dailyKittyEntity.location ?: "",
        dailyKittyEntity.shift_time ?: "",
        dailyKittyEntity.comments ?: "",
        dailyKittyEntity.account_id ?: "",
        dailyKittyEntity.date ?: "",
        dailyKittyEntity.active_status ?: "",
        dailyKittyEntity.created_at ?: "",
        dailyKittyEntity.updated_at ?: "",
        dailyKittyUserEntity?.fromEntityToUserItem()!!,
        dailyKittyAccountsEntity?.fromEntity()!!,
        dailyKitLogSectionwithAllAttributes?.fromEntity()!!
    )

}

data class DailyKittyItem(
    var location: String = "",
    var shiftTime: String = "",
    var comments: String = "",
    var account_id: String = "",
    var date: String = "",
    var id:Int?=null,
    var section: DailyKittySectionItem = DailyKittySectionItem(),
) {
    fun individualItemToJsonObject(purpose: String): JsonObject {
        val itemObject = JsonObject()

        itemObject.addProperty("location", location)
        itemObject.addProperty(
            "shift_time",
            shiftTime
        ) // Assuming you want to keep the JSON key similar to the example
        itemObject.addProperty("comments", comments)
        itemObject.addProperty(
            "date",
            date
        ) // Assuming date is already in ISO format, otherwise apply conversion

        // Assign default specialist if empty
//        val specialistValue = if (section.specialist.isNullOrBlank()) "Utility Specialist" else section.specialist
//        itemObject.addProperty("specialist", specialistValue)



        itemObject.addProperty("specialist", section.specialist)
        itemObject.addProperty("item", section.item)
        itemObject.addProperty("count", section.quantity)
        itemObject.addProperty("account_id", account_id)
        if (!purpose.equals(R.string.create)) {
            itemObject.addProperty("id", id)
        } else itemObject.remove("id")

        // Log.d("Mathes", "My Message Size: ${itemObject.size()} Specialist: $specialistValue")



        return itemObject
    }


    fun checkAllDataPresentOrReturnError(): String? {
        Log.d("DailyKittyItem", "Validating item: specialist='${section.specialist}', item=${section.item}, quantity='${section.quantity}'")

        if (section.specialist.isNullOrBlank()) {
            Log.w("DailyKittyItem", "Validation failed: Specialist is null or blank")
            return "Please select Specialist"
        }

        if (section.item == null || section.item == 0) {
            Log.w("DailyKittyItem", "Validation failed: Item is null or 0 (actual value: ${section.item})")
            return "Please select Item"
        }

        if (section.quantity.isNullOrBlank()) {
            Log.w("DailyKittyItem", "Validation failed: Quantity is null or blank")
            return "Please enter Quantity"
        }

        try {
            val quantityValue = section.quantity.toInt()
            if (quantityValue <= 0) {
                Log.w("DailyKittyItem", "Validation failed: Quantity must be greater than 0 (actual: $quantityValue)")
                return "Quantity must be greater than 0"
            }
        } catch (e: NumberFormatException) {
            Log.w("DailyKittyItem", "Validation failed: Quantity is not a valid number (actual: '${section.quantity}')")
            return "Please enter a valid quantity number"
        }

        Log.d("DailyKittyItem", "Validation passed for item")
        return null
    }
    fun toEntity(userId:String?): DailyKittyListwithAllAttribute {
        val entity = DailyKittyEntity(
            PegDeskApp.getLocalID(),
            userId,
            location,
            shiftTime,
            comments,
            account_id,
            date,
            "active",
            Date().convertDateToUtcTZFormat(),
            Date().convertDateToUtcTZFormat(),
            false
        )

        val inventoryProductEntity = DailyKittyInventoryProductEntity(PegDeskApp.getLocalID(), section.product.name,section.product.type, "active",Date().convertDateToUtcTZFormat(),Date().convertDateToUtcTZFormat())
        val dailyKitLogSectionEntity = DailyKitLogSectionEntity(PegDeskApp.getLocalID(), entity.id,section.specialist, section.item.toString() , section.quantity, "active", Date().convertDateToUtcTZFormat(),Date().convertDateToUtcTZFormat()  )

        val dailyKitLogSectionwithAllAttributes = DailyKitLogSectionswithAllAttributes(dailyKitLogSectionEntity, inventoryProductEntity)

        return DailyKittyListwithAllAttribute(entity,null, null, dailyKitLogSectionwithAllAttributes)

    }

    data class DailyKittySectionItem(
        var specialist: String = "",
        var item: Int? = null, // Changed from Int = 0 to Int? = null
        var quantity: String = "",
        var product: DailyKittyProductItem = DailyKittyProductItem()
    )

    data class DailyKittyProductItem(
       var name: String? = null,
        var type: String? = null,
    )
}
