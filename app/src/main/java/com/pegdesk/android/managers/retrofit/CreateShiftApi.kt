package com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit

import com.google.gson.JsonObject
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CreateShiftApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ShiftCheckApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.UpdateShiftApiResponse
import org.json.JSONObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path


interface CreateShiftApi {
    @POST("shift")
    suspend fun createShift(@Body gsonObject: JsonObject) : Response<CreateShiftApiResponse>

    @POST("shift/user/check")
    suspend fun userCheck(@Body gsonObject: JsonObject) : Response<ShiftCheckApiResponse>

    @PUT("shift/slot/{id}")
    suspend fun updateShift(@Path("id") id: String, @Body gsonObject: JsonObject): Response<UpdateShiftApiResponse>

}