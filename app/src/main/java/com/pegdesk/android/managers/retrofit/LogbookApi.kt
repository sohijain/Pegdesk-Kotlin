package com.pegdesk.android.managers.retrofit

import com.example.example.LogbookAreaResponse
import com.example.example.LogbookResponse
import com.google.gson.JsonObject
import com.pegdesk.android.model.response.LogBookDetailResponse
import com.pegdesk.android.model.retrofit.CreateLogBookRespnse
import com.pegdesk.android.model.retrofit.PresignUrlsResponse
import com.pegdesk.android.model.retrofit.UserModesResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.PDFDetailsApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.LogbookQuestionResponse
import retrofit2.Response
import retrofit2.http.*

interface LogbookApi {
    //logbook/users/logs?status=reviewed&limit=1&page=1
    @GET("logbook/users/logs")
    suspend fun getAllUserModes(
        @Query("status") mode: String,
        @Query("limit") limit: String?,
        @Query("page") page: String?
    ): Response<UserModesResponse>

    @PUT("logbook/{id}/presigned_url")
    suspend fun getPresignURLsWithLogBokId(
        @Path("id") id: String, @Body body: JsonObject
    ): Response<PresignUrlsResponse>

    @Headers("accept-encoding: gzip, deflate, br", "accept-language: en-US,en;q=0.9")
    @POST("logbook/{logbookid}/log")
    suspend fun createLogBook(
        @Path("logbookid") logbookId: String,
        @Body body: JsonObject
    ): Response<CreateLogBookRespnse>

    @PUT("logbook/{logbookAreaId}/log/{logBookId}")
    suspend fun updateLogBook(
        @Path("logbookAreaId") logbookAreaId: String,
        @Path("logBookId")logBookId:String,
        @Body body: JsonObject
    ): Response<CreateLogBookRespnse>


    @GET("logbook/users/logs")
    suspend fun getLogbook(
        @Query("status") status: String,
        @Query("limit") limit: Int?,
        @Query("page") page: Int?,
        @Query("job_name") job_name: String?,
        @Query("logbook_name") logbook_name: String?,
        @Query("logbook_id") logbook_id: String?,
        @Query("from", encoded = true) from: String?,
        @Query("to", encoded = true) to: String?
    ): Response<LogbookResponse>

    @GET("logbook/names")
    suspend fun getLogbookArea(): Response<LogbookAreaResponse>

    @GET("logbook/{logbookAreaId}/log/{logBookId}")
    suspend fun getOneLogBookDetails(
        @Path("logbookAreaId") logbookAreaId: String,
        @Path("logBookId") logBookId: String
    ): Response<LogBookDetailResponse>

    @GET("accounts/{logbookAreaId}/logbook/{logBookId}")
    suspend fun getPDFDetails(
        @Path("logbookAreaId") logbookAreaId: String,
        @Path("logBookId") logBookId: String
    ): Response<PDFDetailsApiResponse>

    @GET("accounts/logbook/{logBookId}")
    suspend fun getPDFDetailsNew(
        @Path("logBookId") logBookId: String
    ): Response<PDFDetailsApiResponse>


    @GET("inspections/feedback_quiz?type=logbook")
    suspend fun getLogbookQuestion(): Response<LogbookQuestionResponse>

    @PUT("logbook/{logbookAreaId}/log/{logBookId}")
    suspend fun denyLogBook(
        @Path("logbookAreaId") logbookAreaId: String,
        @Path("logBookId")logBookId:String,
        @Body body: JsonObject
    ): Response<CreateLogBookRespnse>

}