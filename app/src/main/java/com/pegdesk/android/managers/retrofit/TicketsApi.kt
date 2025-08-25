package com.pegdesk.android.managers.retrofit

import com.google.gson.JsonObject
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.response.*
import com.pegdesk.android.model.retrofit.*
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.repository.com.pegdesk.android.model.response.LocationResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.ListOfAssetApiResponse
import org.json.JSONObject
import retrofit2.Response
import retrofit2.http.*

interface TicketsApi {


    @GET("tickets")
    suspend fun getAllSuperAdminTickets(
        @Query("page") pageNumber: Int,
        @Query("ticket_no_of_rows") noOfRows:Int,
        @Query("mode") mode: String,
         @Query("status") status: String,
        @Query("id") id :String?,
        @Query("job",encoded = true) job:String?,
       @Query("from") from:String?,
        @Query("to") to :String?
       //  @Query("column_name", encoded = true) column_name: String?
    ): Response<TicketsResponse>

    @GET("tickets")
    suspend fun getMySuperAdminTickets(
        @Query("page") pageNumber: Int,
        @Query("ticket_no_of_rows") noOfRows:Int,
        @Query("mode") mode: String,
        @Query("status") status: String,
        @Query("id") id :String?,
        @Query("job",encoded = true) job:String?,
        @Query("from") from:String?,
        @Query("to") to :String?,
        @Query("ticket_info")ticketInfo:String?
    ): Response<TicketsResponse>



    @GET("tickets/user_tickets")
    suspend fun getAllTickets(
        @Query("page") pageNumber: Int,
        @Query("user_ticket_no_of_rows") noOfRows:Int,
        @Query("mode") mode: String,
        @Query("status") status: String,
        @Query("id") id :String?,
        @Query("job",encoded = true) job:String?,
        @Query("from") from:String?,
        @Query("to") to :String?
        //  @Query("column_name", encoded = true) column_name: String?
    ): Response<TicketsResponse>

    @GET("tickets/user_tickets")
    suspend fun getMyTickets(
        @Query("page") pageNumber: Int,
        @Query("user_ticket_no_of_rows") noOfRows:Int,
        @Query("mode") mode: String,
        @Query("status") status: String,
        @Query("id") id :String?,
        @Query("job",encoded = true) job:String?,
        @Query("from") from:String?,
        @Query("to") to :String?,
        @Query("ticket_info")ticketInfo:String?
    ): Response<TicketsResponse>

    @GET("tickets/priority")
    suspend fun getPriorityEscalationTickets(
        @Query("page") pageNumber: Int,
        @Query("ticket_no_of_rows") noOfRows:Int,
        @Query("mode") mode: String,
        @Query("status") status: String,
        @Query("id") id :String?,
        @Query("job",encoded = true) job:String?,
        @Query("from") from:String?,
        @Query("to") to :String?,
    ): Response<TicketsResponse>

    @GET("schedules/ticket")
    suspend fun getScheduleTickets(
        @Query("page") pageNumber: Int,
        @Query("ticket_no_of_rows") noOfRows:Int,
        @Query("mode") mode: String,
        @Query("status") status: String,
        @Query("id") id :String?,
        @Query("job_name",encoded = true) job:String?,
        @Query("title")title:String?,
        @Query("from") from:String?,
        @Query("to") to :String?,
    ): Response<TicketsResponse>


    @GET("schedules/ticket/{id}")
    suspend fun getScheduleAssocaiteTickets(
       @Path("id") id: String,
          @Query("page") pageNumber: Int,
         @Query("ticket_no_of_rows") noOfRows:Int,
         @Query("mode") mode: String,
         @Query("status") status: String,
       @Query("id") eventTicketid :String?,
       @Query("job_name",encoded = true) job:String?,
         @Query("from") from:String?,
         @Query("to") to :String?,
    ): Response<TicketsResponse>

    @GET("inventory/ticket")
    suspend fun getInventoryTickets(
    @Query("page") pageNumber: Int,
    @Query("ticket_no_of_rows") noOfRows:Int,
    @Query("status") status: String,
    @Query("approver")approver:String,
    @Query("manager")manager:String,
    @Query("id")id: String,
    @Query("is_emergency")isEmergency:String
    ): Response<TicketsResponse>

    @GET("inventory/ticket")
        suspend fun getSupervisorTicket(
            @Query("page") pageNumber: Int,
            @Query("ticket_no_of_rows") noOfRows:Int,
            @Query("status") status: String,
            @Query("approver")approver:String,
            @Query("manager")manager:String,
            @Query("id")id: String,

        ):Response<TicketsResponse>


    @GET("inventory/ticket")
    suspend fun getEmergencyTickets(
        @Query("page") pageNumber: Int,
        @Query("ticket_no_of_rows") noOfRows:Int,
        @Query("status") status: String,
        @Query("approver")approver:String,
        @Query("manager")manager:String,
        @Query("is_emergency")isEmergency:Boolean,
        @Query("id")id: String
    ): Response<TicketsResponse>

    @GET("inventory/ticket")
    suspend fun getApprovedTickets(
        @Query("page") pageNumber: Int,
        @Query("ticket_no_of_rows") noOfRows:Int,
        @Query("status") status: String,
        @Query("approver")approver:String,
        @Query("manager")manager:String,
        @Query("is_emergency")isEmergency:String,
        @Query("id") id :String?,
    ): Response<TicketsResponse>


    @POST("tickets")
    @Headers("accept-encoding: gzip, deflate, br","accept-language: en-US,en;q=0.9")
    suspend fun createTicket(
        @Body body: JsonObject
    ): Response<TicketDetailResponse>

    @POST("inventory/ticket")
    suspend fun createInventoryTicket(@Body body: JsonObject):Response<TicketInventoryResponse>


    @PUT("inventory/ticket/{id}/status")
    suspend fun updateInventoryTicketStatus(@Path("id")id: String,@Body body: JsonObject):Response<TicketInventoryResponse>

    @Headers("accept-encoding: gzip, deflate, br","accept-language: en-US,en;q=0.9")
    @PUT("tickets/{id}")
    suspend fun updateTicket(@Path("id")id:String,
        @Body body: JsonObject
    ): Response<TicketDetailResponse>

  @Headers("accept-encoding: gzip, deflate, br","accept-language: en-US,en;q=0.9")
    @GET("tickets/priority/{id}")
    suspend fun getPriorityTicketDetail(@Path("id")id:String): Response<PegAssureTicketDetailResponse>

    @GET("inventory/ticket/{id}")
    suspend fun getInventoryTicketDetails(@Path("id")id: String):Response<TicketsResponse>

    @GET("inventory/ticket/{id}")
    suspend fun getParticularInventoryTicketDetails(@Path("id")id:String):Response<TicketInventoryResponse>
    @PUT("inventory/ticket/{box_id}/status")
    suspend fun updateBoxStatus(@Path("box_id")id: String,@Body jsonObject: JsonObject):Response<TicketInventoryResponse>

    @PUT("inventory/ticket/{ticket_id}/status")
    suspend fun updatePickupTicketStatus(@Path("ticket_id")ticket_id: String,@Body body: JsonObject):Response<TicketInventoryResponse>

    @GET("inventory/location")
    suspend fun getLocationDetails(@Query ("active_status")activeStatus:String,@Query("isAssociated")associated:Boolean,@Query("name")name:Boolean):Response<LocationResponse>


    @POST("inventory/asset/checkOut")
    suspend fun scanAssetCheckIn(@Body jsonObject: JsonObject):Response<TicketInventoryResponse>

    @PUT("inventory/asset/checkIn/{id}")
    suspend fun assetCheckOut(@Path("id")id: String,@Body jsonObject: JsonObject):Response<TicketInventoryResponse>

    @GET("inventory/asset/sub/info/{id}")
    suspend fun getAssetDetails(@Path("id")id: String):Response<CheckInResponse>



    @Headers("accept-encoding: gzip, deflate, br","accept-language: en-US,en;q=0.9")
    @PUT("tickets/{id}")
    suspend fun updateEscalationTicket(@Path("id")id:String,
                             @Body body: JsonObject
    ): Response<EscalationTicketDetails>

    @DELETE("tickets/{id}")
    suspend fun deleteTicket(@Path("id")id:String): Response<BaseResponse>

    @DELETE("inventory/ticket/{id}")
    suspend fun deleteInventoryTicket(@Path("id")id: String):Response<BaseResponse>

    @PUT("tickets/{id}/resolve_ticket")
    suspend fun createComment(@Path("id")id:String,
                             @Body body: JsonObject
    ): Response<TicketDetailResponse>
    @PUT("tickets/{id}/resolve_ticket")
    suspend fun createCommentwithoutDueDate(@Path("id")id:String,
                                        @Body body: JsonObject
    ): Response<EscalationTicketDetails>
    @PATCH("tickets/{id}/presigned_photo_url")
    suspend fun getPresignURLsWithTicketId(@Path("id")id:String, @Body body:JsonObject
    ): Response<PresignUrlsResponse>

    @PATCH("comments/{id}/presigned_photo_url")
    suspend fun getPresignURLsWithCommentId(@Path("id")id:String, @Body body:JsonObject
    ): Response<PresignUrlsResponse>

    @PATCH("inventory/ticket/{id}/presigned_photo_url")
    suspend fun getPresignURLsWithInventoryTicketId(@Path("id")id:String, @Body body:JsonObject
    ): Response<PresignUrlsResponse>







}