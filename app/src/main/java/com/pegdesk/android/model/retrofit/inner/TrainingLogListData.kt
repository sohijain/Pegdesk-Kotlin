package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import androidx.room.Ignore
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.convertDateToIso
import com.pegdesk.android.convertDateToIsoMillis
import com.pegdesk.android.convertDateToTZFormat
import com.pegdesk.android.convertToUtcTzFormat
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamCheckListLogEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TrainingLogListEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.LogListDataWithAllAttributes
import java.io.Serializable
import java.util.Date

data class TrainingLogListData(
    @SerializedName("id") val id: String? = null,
    @SerializedName("user_id") val userId: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("instructor") val instructor: String? = null,
    @SerializedName("date") val date: String? = null,
    @SerializedName("verification_code") val verificationCode: String? = null,
    @SerializedName("location") val location: String? = null,
    @SerializedName("active_status") val activeStatus: String? = null,
    @SerializedName("created_at") @Ignore val createdAt: String? = null,
    @SerializedName("updated_at") @Ignore val updatedAt: String? = null
) {

    fun toEntity(): TrainingLogListEntity {

        val convertedDate : String?
        if(date!=null && date.contains("T")){
            convertedDate = date
        }else{
            convertedDate = date?.convertDateToIsoMillis()
        }
        return TrainingLogListEntity(
            id ?: PegDeskApp.getLocalID(),
            instructor,
            location,
            title,
            convertedDate,
            verificationCode,
            is_sync = true,
            createdAt ?: Date().convertToUtcTzFormat(),
            updatedAt ?: Date().convertToUtcTzFormat()
        )
    }

    fun toIndividualJsonObject(): JsonObject {
        val itemObject = JsonObject()
        itemObject.addProperty("id", id)
        itemObject.addProperty("user_id", userId)
        itemObject.addProperty("instructor", instructor)
        itemObject.addProperty("location", location)
        itemObject.addProperty("title", title)
        if(date!!.contains("T")){
            itemObject.addProperty("date", date)
        }
        else{
            itemObject.addProperty("date", date?.convertDateToIso())
        }
        itemObject.addProperty("verification_code", verificationCode)
        return itemObject;
    }

}

fun TrainingLogListEntity.fromEntity(): TrainingLogListData {
    return TrainingLogListData(
        id,
        "", title,
        instructor,
        date,
        verification_number,
        location,
        "",
        created_at,
        updated_at
    )
}