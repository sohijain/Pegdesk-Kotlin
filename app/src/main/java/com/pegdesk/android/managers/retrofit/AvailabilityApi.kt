package com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit

import com.app.immortal.models.GetFrontlineUserApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetAvailabilityApiResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query


interface AvailabilityApi {

    @GET("availability")
    suspend fun getAvailability(
        @Query("from") fromDate: String,
        @Query("to") toDate: String,
    ): Response<GetAvailabilityApiResponse>


    @GET("users/list")
    suspend fun getUserList() : Response<GetFrontlineUserApiResponse>

}