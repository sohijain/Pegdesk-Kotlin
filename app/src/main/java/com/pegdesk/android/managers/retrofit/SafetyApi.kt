package com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit

import com.example.example.LogbookAreaResponse
import com.example.example.LogbookResponse
import com.google.gson.JsonObject
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.response.LogBookDetailResponse
import com.pegdesk.android.model.retrofit.CreateLogBookRespnse
import com.pegdesk.android.model.retrofit.PresignUrlsResponse
import com.pegdesk.android.model.retrofit.UserModesResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.PDFDetailsApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.LogbookQuestionResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.VehicleUnitResponse
import retrofit2.Response
import retrofit2.http.*

interface SafetyApi {
    @GET("inspections/feedback_quiz?type=vehicle_inspection")
    suspend fun getVehicleUnit(): Response<VehicleUnitResponse>

    @POST("safety/vechile_inspection")
    suspend fun addVehicle(@Body gsonObject: JsonObject): Response<BaseResponse>

    @GET("inspections/feedback_quiz?type=golf_cart_inspection")
    suspend fun getGolfCartUnit(): Response<VehicleUnitResponse>

    @POST("safety/golf_cart_inspection")
    suspend fun addGolfCart(@Body gsonObject: JsonObject): Response<BaseResponse>
    @POST("safety/trailer_inspection")
    suspend fun addTrailerInspection(@Body gsonObject: JsonObject): Response<BaseResponse>

    @GET("safety/units/list")
    suspend fun getUnit(@Query("type") type: String?): Response<VehicleUnitResponse>

}