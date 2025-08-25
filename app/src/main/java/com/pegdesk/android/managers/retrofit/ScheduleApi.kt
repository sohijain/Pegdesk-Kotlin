package com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit

import com.app.immortal.models.CHICheckApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ScheduleApiResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface ScheduleApi {
    @GET("https://stage-payroll.pegdesk.com/api/v1/task/schedule")
    suspend fun getScheduleUser(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
        @Query("taskName") taskName: String,
        @Query("from") from: String,
        @Query("to") to: String
    ): Response<ScheduleApiResponse>
}