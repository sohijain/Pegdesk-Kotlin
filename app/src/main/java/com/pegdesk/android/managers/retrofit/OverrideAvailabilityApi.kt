package com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit

import com.google.gson.JsonObject
import com.pegdesk.android.repository.com.pegdesk.android.model.response.FrontlineMyshiftsApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetOverrideAvailabilityRequestApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.LeaveApprovedApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.OverrideApprovedApiResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query


interface OverrideAvailabilityApi {

    @GET("availability/overwrite")
    suspend fun getOverrideAvailabilityRequested(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 1000,
        @Query("status") status: String = "requested"
    ): Response<GetOverrideAvailabilityRequestApiResponse>

    @GET("availability/overwrite")
    suspend fun getOverrideAvailabilityApproved(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 1000,
        @Query("status") status: String = "approved"
    ): Response<GetOverrideAvailabilityRequestApiResponse>

    @GET("availability/overwrite")
    suspend fun getOverrideAvailabilityRejected(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 1000,
        @Query("status") status: String = "rejected"
    ): Response<GetOverrideAvailabilityRequestApiResponse>


    @GET("availability/overwrite")
    suspend fun getFLOverrideAvailabilityRequested(
        @Query("userId") userId: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 1000,
        @Query("status") status: String = "requested"
    ): Response<GetOverrideAvailabilityRequestApiResponse>

    @GET("availability/overwrite")
    suspend fun getFLOverrideAvailabilityApproved(
        @Query("userId") userId: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 1000,
        @Query("status") status: String = "approved"
    ): Response<GetOverrideAvailabilityRequestApiResponse>

    @GET("availability/overwrite")
    suspend fun getFLOverrideAvailabilityRejected(
        @Query("userId") userId: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 1000,
        @Query("status") status: String = "rejected"
    ): Response<GetOverrideAvailabilityRequestApiResponse>

    @PUT("availability/overwrite/status/{id}")
    suspend fun OverrideAvailabilityApproved(
        @Path("id") id: String,
        @Body gsonObject: JsonObject
    ): Response<OverrideApprovedApiResponse>

    @GET("shift/slot")
    suspend fun getFrontlineMyShifts(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 1000,
        @Query("userId") userId: String
    ): Response<FrontlineMyshiftsApiResponse>

    @GET("shift/slot")
    suspend fun getFrontlineMyShiftsWithException(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 1000,
        @Query("userId") userId: String,
        @Query("exception") exception: String
    ): Response<FrontlineMyshiftsApiResponse>

    @GET("shift/slot")
    suspend fun getFrontlineMyShiftsDates(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 1000,
        @Query("userId") userId: String,
        @Query("from") from: String,
        @Query("to") to: String
    ): Response<FrontlineMyshiftsApiResponse>

    @GET("shift/slot")
    suspend fun getFrontlinePastShifts(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 1000,
        @Query("isPast") isPast: String = "true",
        @Query("currentDate") currentDate: String,
        @Query("userId") userId: String
    ): Response<FrontlineMyshiftsApiResponse>

    @GET("shift/slot")
    suspend fun getFrontlineFutureShifts(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 1000,
        @Query("isFuture") isPast: String = "true",
        @Query("currentDate") currentDate: String,
        @Query("userId") userId: String
    ): Response<FrontlineMyshiftsApiResponse>

    @GET("shift/slot")
    suspend fun getFrontlineMyShiftStatus(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 1000,
        @Query("userId") userId: String,
        @Query("status") status: String = "created"
    ): Response<FrontlineMyshiftsApiResponse>

    @GET("shift/slot")
    suspend fun shiftTimecardCorrection(
        @Query("userId") page: String,
        @Query("accountId") accountId: String,
        @Query("date") date: String
    ): Response<FrontlineMyshiftsApiResponse>

    @GET("shift/slot")
    suspend fun shiftSlots(
        @Query("userId") page: String,
        @Query("date", encoded = true) date: String
    ): Response<FrontlineMyshiftsApiResponse>


}