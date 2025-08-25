package com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit

import com.google.gson.JsonObject
import com.pegdesk.android.model.pojo.AllShiftSlotsDataTimeCard
import com.pegdesk.android.model.pojo.FaceRecognitionLoginModel
import com.pegdesk.android.model.response.CreateTimeCardCorrectionResponse
import com.pegdesk.android.model.response.FrontLineSubTicketResponse
import com.pegdesk.android.model.response.LoginApiResponse
import com.pegdesk.android.model.response.OneShiftDetailsResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.*
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.PayrollFrontlineApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.PayrollFrontlineSubTaskApiResponse
import retrofit2.Response
import retrofit2.http.*


interface PayrollFrontlineApi {

    @GET("task/schedule")
    suspend fun getPayrollFrontlineTickts(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 1000
    ): Response<PayrollFrontlineApiResponse>

    @GET("task/schedule/{id}/tickets")
    suspend fun getPayrollSubTaskFrontlineTickets(
        @Path("id") id: String,
        @Query("page") pageNumber: Int,
        @Query("limit") limit: Int,
        @Query("fromDate") fromDate: String,
        @Query("toDate") toDate: String,
        @Query("id") ticketId: String?,
        @Query("account") account: Boolean = true,
        @Query("scheduleTask") scheduleTask: Boolean = true,
        @Query("attachments") attachments: Boolean = true,
        @Query("dataIds") dataIds: Boolean = true
    ): Response<FrontLineSubTicketResponse>

    suspend fun getPayrollFrontlineTickets(@Path("id") id: String): Response<PayrollFrontlineSubTaskApiResponse>


    @GET("task/schedule")
    suspend fun getPayrollAllFrontlineTickets(
        @Query("page") pageNumber: Int,
        @Query("limit") limit: Int,
        @Query("from") fromDate: String,
        @Query("to") toDate: String,
        @Query("id") ticketId: String?
    ): Response<FrontLineTicketResposne>


    @GET("task/schedule")
    suspend fun getPayrollAllFrontlineTicketswithOutDates(
        @Query("page") pageNumber: Int,
        @Query("limit") limit: Int,
        @Query("id") ticketId: String?
    ): Response<FrontLineTicketResposne>

    @POST("shift/timecard")
    suspend fun createTimeCardCorrection(@Body body:JsonObject):Response<CreateTimeCardCorrectionResponse>

    @GET("shift/timecard/{id}")
    suspend fun getTimeCardDetails(@Path("id")id: String):Response<CreateTimeCardCorrectionResponse>

    @POST("shift/timecard")
    suspend fun createTimeCardCorrectionNew(@Body body:JsonObject):Response<UpdateTimeCardApiResponse>

    @PUT("shift/timecard/{id}")
    suspend fun updateTimeCardDetails(
        @Path("id")id: String,
        @Body body:JsonObject
    ):Response<UpdateTimeCardApiResponse>

    @GET("shift/slot/one/{id}")
    suspend fun getOneShiftDetails(@Path("id")id: String):Response<OneShiftDetailsResponse>

    @GET("shift/slot")
    suspend fun getAllShiftDetailsSlot(
        @Query("page") pageNumber: Int,
        @Query("limit") limit: Int,
        @Query("date") date: String?
    ): Response<AllShiftSlotsDataTimeCard>

    @POST("config/face/recognize")
    suspend fun faceCheck(@Body gsonObject: JsonObject): Response<FaceRecognitionLoginModel>

}

