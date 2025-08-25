package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.convertDateToIso
import com.pegdesk.android.convertDateToIsoMillis
import com.pegdesk.android.convertDateToTZFormat
import com.pegdesk.android.convertToUtcTzFormat
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TrainingLogListEntity
import java.util.Date

data class TrainingLogItem(
    var instructor : String = "",
    var location : String = "",
    var title : String = "",
    var date : String = "",
    var verificationNumber: String = ""
    ){

    fun individualItemToJsonObject(): JsonObject{

            val itemObject = JsonObject()
            itemObject.addProperty("instructor", instructor)
            itemObject.addProperty("location", location)
            itemObject.addProperty("title", title)
            itemObject.addProperty("date", date.convertDateToIso())
            itemObject.addProperty("verification_code",verificationNumber)


        return itemObject;
    }

    fun toEntity() : TrainingLogListEntity{
        val convertedDate:String
        if(date.contains("T")){
            convertedDate = date
        }else{
            convertedDate = date.convertDateToIsoMillis()
        }
        return TrainingLogListEntity(PegDeskApp.getLocalID(), instructor,location,title,convertedDate,verificationNumber,false, Date().convertToUtcTzFormat(), Date().convertToUtcTzFormat())
    }
}

