/*
package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.JsonObject
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.convertDateToUtcTZFormat
import com.pegdesk.android.database.entities.UserEntity
import com.pegdesk.android.model.retrofit.inner.fromEntityToUserItem
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.DailyKitLogSectionEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.DailyKittyEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.DailyKittyListwithAllAttribute
import java.util.*

data class DailyKittyItem(
    var location: String = "",
    var shiftTime: String = "",
    var comments: String = "",
    var date: String = "",
    var id:Int?=null,
    var section: Section = Section()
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

        itemObject.addProperty("specialist", section.specialist)
        itemObject.addProperty("item", section.item)
        itemObject.addProperty("count", section.quantity)
        if (!purpose.equals(R.string.create)) {
            itemObject.addProperty("id", id)
        } else itemObject.remove("id")

        return itemObject
    }

    fun checkAllDataPresentOrReturnError(): String? {
        if (section.item == null) {
            return "Please select Item"
        } else if (section.quantity == null || section.quantity.toString().isBlank()) {
            return "Please enter Quantity"
        } else if (section.specialist == null || section.specialist!!.isBlank()) {
            return "Please enter Specilaist"
        }
        return null
    }

    fun toEntity(): DailyKittyEntity {
        return DailyKittyEntity(
            Random().nextInt(1),
            PegDeskApp.getLocalID(),
            location,
            shiftTime,
            comments,
            date,
            "active",
            Date().convertDateToUtcTZFormat(),
            Date().convertDateToUtcTZFormat(),
            isSync = true

        )
    }


    data class Section(
        var specialist: String = "",
        var item: Int = 0,
        var quantity: String = ""
    ) {
        fun toEntity(): DailyKitLogSectionEntity {
            return DailyKitLogSectionEntity(
                Random().nextInt(1),
                PegDeskApp.getLocalID(),
                specialist,
                item,
                quantity.toInt(),
                "active",
                Date().convertDateToUtcTZFormat(),
                Date().convertDateToUtcTZFormat(),
            )
        }
    }


    */
/*fun toEntity(
        isSync: Boolean,
        dailyKittyEntities: DailyKittyEntity,
        dailyKitLogSectionEntity: DailyKitLogSectionEntity,
        userEntity: UserEntity
    ): DailyKittyListwithAllAttribute {

        val dailyKittyEntity = DailyKittyEntity(
            dailyKittyEntities.id,
            dailyKittyEntities.user_id,
            dailyKittyEntities.location,
            dailyKittyEntities.shift_time,
            dailyKittyEntities.comments,
            dailyKittyEntities.date,
            "active",
            Date().convertDateToUtcTZFormat(),
            Date().convertDateToUtcTZFormat(),
            isSync
        )



        return DailyKittyListwithAllAttribute(
            dailyKittyEntity,
            userEntity,
            dailyKitLogSectionEntity
        )

    }*//*

}


*/
