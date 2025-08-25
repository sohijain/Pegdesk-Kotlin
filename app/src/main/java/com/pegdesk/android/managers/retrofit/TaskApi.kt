package com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit

import com.bitcot.temocare.client.models.gson.SubTaskTicketsData
import com.google.gson.JsonObject
import com.pegdesk.android.model.response.*
import com.pegdesk.android.model.retrofit.*
import com.pegdesk.android.model.retrofit.inner.CommentAttributeItem
import com.pegdesk.android.repository.com.pegdesk.android.model.response.*
import org.json.JSONObject
import retrofit2.Response
import retrofit2.http.*


interface TaskApi {

    @GET("task/schedule/{id}/tickets")
    suspend fun getSubTaskTickets(@Path("id") id: String): Response<SubTaskTicketsData>


    @GET("task/schedule")
    suspend fun getAllSchedule(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 1000,
       // @Query("taskName") taskName: String,
        @Query("from") from: String,
        @Query("to") to: String
    ): Response<AllScheuduleResponse>


    @GET("task/schedule/{id}tickets")
    suspend fun getScheduleDetails(@Path("id")id: String,
    @Query("attachments")attachments: Boolean):Response<AllScheuduleResponse>

    @GET("admin/department")
    suspend fun getDepartment():Response<DepartmentResponse>

    @GET("department")
    suspend fun getFrontLineLoginDepartment():Response<DepartmentResponse>
    @Headers("accept-encoding: gzip, deflate, br","accept-language: en-US,en;q=0.9")
    @POST("leave")
    suspend fun createLeave(@Body body: JsonObject
    ):Response<CreateLeaveRequestItem>


    @Headers("accept-encoding: gzip, deflate, br","accept-language: en-US,en;q=0.9")
    @PUT("leave/{id}")
    suspend fun updateLeave(@Path("id")id:String,
                             @Body body: JsonObject
    ): Response<CreateLeaveRequestItem>

    @PATCH("config/presignUrl")
    suspend fun getPresignURLsWithTicketId(@Query("name")name:String,@Body body: JsonObject): Response<PresignUrlsResponse>

    @PATCH("config/presignUrl")
    suspend fun getPresignURLsforComments(@Query("name")name:String,@Body body: JsonObject): Response<PresignUrlsResponse>

    @GET("users/list")
    suspend fun getManagerList(@Query("leaveManagers")leaveManagers:Boolean,@Query("accountId")accountId :String):Response<ManagerNameResposne>

    @GET("task/schedule/{id}/tickets/{ticket_id}")
    suspend fun getPayrollSubTickets(@Path("id") id: String, @Path("ticket_id") ticket_id: String): Response<FrontlLineSubTicketResponse>

    @PUT("task/schedule/{id}/tickets/{ticket_id}")
    suspend fun resolvedTicket(@Path("id") id: String, @Path("ticket_id") ticket_id: String,@Body body: JsonObject): Response<FrontlLineSubTicketResponse>

    @POST("comments")
    suspend fun createComment(@Body body: JsonObject):Response<CreateCommentResponse>

    @GET("leave/{ticket_id}")
    suspend fun getLeaveDetails(@Path("ticket_id")ticket_id:String):Response<CreateLeaveRequestItem>

    @POST("availability")
    suspend fun addAvailability(@Body body: JsonObject):Response<CreateAvailabilityResponse>

    @POST("availability/overwrite")
    suspend fun overwriteAvailability(@Body body: JsonObject):Response<OverRideAvailabilityReponse>

    @GET("availability/{frontLineId}")
    suspend fun getAvailability(@Path("frontLineId")frontLineId:String,@Query("from", encoded = true)fromDate:String,@Query("to", encoded = true)toDate:String):Response<AvailabilityDetailsResponse>

    @GET("availability/calendar")
    suspend fun getAvailabilityNew(@Query("user_id")frontLineId:String,@Query("from", encoded = true)fromDate:String,@Query("to", encoded = true)toDate:String, @Query("timezone", encoded = true)timezone:String):Response<AvailabilityDetailsNewResponse>


    @GET("shift/slot")
    suspend fun getShiftDetails(@Query("userId")userId:String,@Query("from", encoded = true)fromDate:String,@Query("to", encoded = true)toDate:String):Response<ShiftDetailsResponse>


}