package com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit

import com.app.immortal.models.PayrollFrontlineUserApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.FrontLineTicketResposne
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ShiftUserDetailsApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.FrontLineUserFilterResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query


interface PayrollFrontlineUserApi {

    @GET("frontlines")
    suspend fun getFrontlineUserList() : Response<PayrollFrontlineUserApiResponse>

    @GET("frontlines/{id}")
    suspend fun getFrontlineFilterUserList(
        @Path("id") id: String,
        @Query("page") pageNumber: Int,
        @Query("limit") limit: Int,
        @Query("fromDate") fromDate: String,
        @Query("toDate") toDate: String,
        @Query("id") ticketId: String?
    ) : Response<FrontLineUserFilterResponse>

    @GET("frontlines/{id}")
    suspend fun getFrontlineUserDetail(
        @Path("id") id: String
    ) : Response<ShiftUserDetailsApiResponse>


    @GET("frontlines")
    suspend fun getFrontlineFilterUserListDetails(
        @Query("page") pageNumber: Int,
        @Query("limit") limit: Int,
        @Query("name") name: String?,
        @Query("id") id: String?
    ): Response<FrontLineUserFilterResponse>

    @GET("frontlines")
    suspend fun getFrontlineFilterUserListDetailsCommon(
        @Query("page") pageNumber: Int,
        @Query("limit") limit: Int,
        @Query("id") ticketId: String?
    ): Response<FrontLineUserFilterResponse>


    @GET("frontlines")
    suspend fun frontlinenewlist(
        @Query("size") size: Int,
        @Query("page") page: Int,
        @Query("name") name: String,
        @Query("id") id: String
    ): Response<PayrollFrontlineUserApiResponse>


}