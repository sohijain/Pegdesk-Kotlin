package com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit

import com.google.gson.JsonObject
import com.pegdesk.android.model.response.FrontLineSubTicketResponse
import com.pegdesk.android.model.retrofit.FrontLineUpdateLeaveResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllNewLeaves
import com.pegdesk.android.repository.com.pegdesk.android.model.response.DeleteLeaveApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetAllLeaveApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetLeaveDetailsApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.LeaveApprovedApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.NewLeaveApiResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query


interface LeaveApi {

    @GET("leave")
    suspend fun getAllLeave(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 1000
    ): Response<GetAllLeaveApiResponse>

    @GET("leave")
    suspend fun getAllLeaveNew(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 1000
    ): Response<NewLeaveApiResponse>

    @GET("leave/{id}")
    suspend fun getLeaveDetails(@Path("id") id: String): Response<GetLeaveDetailsApiResponse>

    @DELETE("leave/{id}")
    suspend fun deleteLeave(@Path("id") id: Int) : Response<DeleteLeaveApiResponse>

    @PUT("leave/status/{id}")
    suspend fun leaveApproved(
        @Path("id") id: String,
        @Body gsonObject: JsonObject
    ): Response<LeaveApprovedApiResponse>

    @GET("leave")
    suspend fun getLeaveUpdateTickets(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
        @Query("status") status: String,
        @Query("from") from: String?,
        @Query("to") to: String?
    ): Response<FrontLineUpdateLeaveResponse>

    @GET("leave")
    suspend fun getLeaveUpdateTicketswithType(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
        @Query("status") status: String,
        @Query("type") type: String,
        @Query("from") from: String?,
        @Query("to") to: String?
    ): Response<FrontLineUpdateLeaveResponse>

}