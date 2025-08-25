package com.pegdesk.android.model.retrofit

import com.google.gson.Gson
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.response.LoginApiResponse
import com.pegdesk.android.model.response.LoginModel
import com.pegdesk.android.model.retrofit.inner.AreasItem
import com.pegdesk.android.model.retrofit.inner.FrontlineTasks
import com.pegdesk.android.model.retrofit.inner.LastSync
import java.lang.reflect.Type
import com.google.gson.reflect.TypeToken
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.retrofit.inner.TodaysFrontLineTasks


data class HistoryResponse(

    @field:SerializedName("last_sync")
    val lastSync: LastSync? = null,

    @field:SerializedName("timezone")
    val timezone: String? = null,

    @field:SerializedName("areas")
    val areas: List<AreasItem>? = null,

    @field:SerializedName("total_no_of_pages")
    val totalNoOfPages: Int? = null,

    @field:SerializedName("frontline_tasks")
    val frontlineTasks: FrontlineTasks? = null,
) : BaseResponse() {

    class HistoryResponseDeserializer : JsonDeserializer<HistoryResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): HistoryResponse {
            val gson = Gson()
            val jsonObject = json!!.asJsonObject
            val lastSyncObject: LastSync?
            val timezoneString: String?
            val areasList: List<AreasItem>?
            val noOfPages: Int?
            val frontlineTasksObject: FrontlineTasks?

            if (jsonObject.has("last_sync"))
                lastSyncObject =
                    gson.fromJson(jsonObject.getAsJsonObject("last_sync"), LastSync::class.java)
            else
                lastSyncObject = null

            if (jsonObject.has("timezone"))
                timezoneString = jsonObject.get("timezone").asString
            else
                timezoneString = null

            if (jsonObject.has("total_no_of_pages"))
                noOfPages = jsonObject.get("total_no_of_pages").asInt
            else
                noOfPages = null

            if (jsonObject.has("areas")) {
                val listType = object : TypeToken<ArrayList<AreasItem>?>() {}.type
                areasList = gson.fromJson(jsonObject.getAsJsonArray("areas"), listType)
            } else
                areasList = null

            if (jsonObject.has("frontline_tasks")) {
                val frontlineObjects = jsonObject.getAsJsonObject("frontline_tasks")
                val todayDate = DateHelper.getCurrentOnlyDate()
                val todaysList: TodaysFrontLineTasks?
                if (frontlineObjects.has(todayDate)) {
                    todaysList = gson.fromJson(
                        frontlineObjects.getAsJsonObject(todayDate),
                        TodaysFrontLineTasks::class.java
                    )
                } else
                    todaysList = null
                frontlineTasksObject = FrontlineTasks(todaysList)
            } else
                frontlineTasksObject = null


            val historyResponse = HistoryResponse(
                lastSyncObject,
                timezoneString,
                areasList,
                noOfPages,
                frontlineTasksObject
            )

            return historyResponse
        }
    }
}