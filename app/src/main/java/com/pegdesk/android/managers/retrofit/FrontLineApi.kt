package com.pegdesk.android.managers.retrofit

import com.google.gson.JsonObject
import com.pegdesk.android.model.response.CreateTaskModel
import com.pegdesk.android.model.response.ScanModel
import com.pegdesk.android.model.response.StatusRepsonse
import com.pegdesk.android.model.retrofit.HistoryResponse
import org.json.JSONObject
import retrofit2.Response
import retrofit2.http.*

interface FrontLineApi {
    @Headers("accept-encoding: gzip, deflate, br", "accept-language: en-US,en;q=0.9")
    @PUT("areas/timeslots/{id}/schedule_status")
    suspend fun updateSchedule(
        @Path("id") id: String?,
        @Body body: JsonObject
    ): Response<StatusRepsonse>

    @GET("areas/{area_id}")
    suspend fun scanQr(@Path("area_id") areaId: String?):Response<ScanModel>

    @PUT("areas/{id}/create_task")
    suspend fun createTask(@Path("id")id:String): Response<CreateTaskModel>

    @FormUrlEncoded
    @POST("accounts/{id}/history")
    suspend fun getHistory(@Path("id")id:String,@FieldMap hashMap: HashMap<String,Any>): Response<HistoryResponse>

}