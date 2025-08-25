package com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit

import com.app.immortal.models.ClockinApiResponse
import com.app.immortal.models.FaceRecognizeApiResponse
import com.app.immortal.models.GetOneSwapRequestApiResponse
import com.app.immortal.models.MealPenaltyApiResponse
import com.app.immortal.models.RateListsApiResponse
import com.app.immortal.models.TimecardCorrectionDetailsApiResponse
import com.app.immortal.models.TimecardCorrectionRequestApiResponse
import com.app.immortal.models.TimesheetListsApiResponse
import com.google.gson.JsonObject
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AvailablityResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CSVExportApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ClockOutApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.DeleteLeaveApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.EditShiftApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.FacetimeApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetAllShiftApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetAllSwapListApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetAvailablitySlotsApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetCurrentTicketsApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetCurrentTicketsNewApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetJobsListsApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetShiftAndTimeApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetShiftListBasedOnIDApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetShiftScheduleDetailsApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetSwapAvailablityApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetUserListsApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.MealBreakApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.TeamChecklistApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.UpdateShiftScheduleDetailsApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.ShiftApprovedApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.ShiftDetailResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.ShiftResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.UserApiResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query


interface ShiftApi {
    @GET("shift")
    suspend fun getShift(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 1000,
        @Query("accountName") selectedJobId: String?,
        @Query("from", encoded = false) fromTzDate: String?,
        @Query("to", encoded = false) toTzDate: String?,
    ): Response<ShiftResponse>

    @GET("shift/{id}")
    suspend fun getEditShift(
        @Path("id") id: String
    ): Response<EditShiftApiResponse>

    @GET("shift/slot/{id}")
    suspend fun getShiftLists(
        @Path("id") id: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 1000,
        @Query("status") selectedJobId: String?,
        @Query("from", encoded = true) fromTzDate: String?,
        @Query("to", encoded = true) toTzDate: String?
    ): Response<ShiftDetailResponse>

    @GET("shift/slot/one/{id}")
    suspend fun getShiftDetailsList(
        @Path("id") id: String
    ): Response<GetShiftScheduleDetailsApiResponse>

    @GET("shift/swap")
    suspend fun getAllSwapList(
    ): Response<GetAllSwapListApiResponse>

    @GET("shift/swap")
    suspend fun getSwapListsRequested(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 1000,
        @Query("status") status: String = "requested"
    ): Response<GetAllSwapListApiResponse>

    @GET("shift/swap")
    suspend fun getSwapListsApproved(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 1000,
        @Query("status") status: String = "approved"
    ): Response<GetAllSwapListApiResponse>

    @GET("shift/swap")
    suspend fun getSwapListsRejected(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 1000,
        @Query("status") status: String = "rejected"
    ): Response<GetAllSwapListApiResponse>

    @GET("shift/swap")
    suspend fun getFLSwapListsRequested(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 1000,
        @Query("status") status: String = "requested",
        @Query("userId") userId: String
    ): Response<GetAllSwapListApiResponse>

    @GET("shift/swap")
    suspend fun getFLSwapListsApproved(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 1000,
        @Query("status") status: String = "approved",
        @Query("userId") userId: String
    ): Response<GetAllSwapListApiResponse>

    @GET("shift/swap")
    suspend fun getFLSwapListsRejected(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 1000,
        @Query("status") status: String = "rejected",
        @Query("userId") userId: String
    ): Response<GetAllSwapListApiResponse>

    @GET("shift/swap/{id}")
    suspend fun getOneSwapDetails(
        @Path("id") id: String
    ): Response<GetOneSwapRequestApiResponse>

    @GET("availability")
    suspend fun getAvilablity(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 1000,
        @Query("userName") selectedUserId: String?,
        @Query("from", encoded = false) fromTzDate: String?,
        @Query("to", encoded = false) toTzDate: String?,
    ): Response<AvailablityResponse>

    @GET("users/list")
    suspend fun getUserList(
        @Query("roles") page: String = "frontline"
    ): Response<GetUserListsApiResponse>

    @GET("users/list")
    suspend fun getUserListShift(
        @Query("roles") roles: String,
        @Query("shiftDetailId") shiftDetailId: String
    ): Response<UserApiResponse>

    @GET("accounts/list")
    suspend fun getJobsList(
        @Query("address") page: String = "true"
    ): Response<GetJobsListsApiResponse>

    @GET("accounts/list")
    suspend fun getSelectedJobsList(
        @Query("userId") userId: String,
        @Query("address") page: String = "true"
    ): Response<GetJobsListsApiResponse>

    @PUT("shift/swap/{id}")
    suspend fun shiftApproved(
        @Path("id") id: String,
        @Body gsonObject: JsonObject
    ): Response<ShiftApprovedApiResponse>

    @PUT("shift/slot/{id}")
    suspend fun updateShiftDetails(
        @Path("id") id: String,
        @Body gsonObject: JsonObject
    ): Response<UpdateShiftScheduleDetailsApiResponse>

    @PUT("shift/exception")
    suspend fun updateShiftException(
        @Body gsonObject: JsonObject
    ): Response<BaseResponse>

    @PUT("shift/slot/status/{id}")
    suspend fun cancelShift(
        @Path("id") id: String,
        @Body gsonObject: JsonObject
    ): Response<GetShiftScheduleDetailsApiResponse>

    @DELETE("shift/{id}")
    suspend fun deleteShift(
        @Path("id") id: String
    ): Response<DeleteLeaveApiResponse>

    @GET("users/list")
    suspend fun getUsersWithRoles(
        @Query("roles") roles: String,
        @Query("accountId") accountId: String
    ): Response<UserApiResponse>

    @POST("shift/swap")
    suspend fun createSwap(@Body gsonObject: JsonObject): Response<GetAllShiftApiResponse>

    @GET("shift/list")
    suspend fun getShiftListId(
        @Query("userId") userId: Int,
        @Query("date") date: String
    ): Response<GetShiftListBasedOnIDApiResponse>

    @GET("shift/slot/list")
    suspend fun getAvailShiftListId(
        @Query("userId") userId: Int,
        @Query("date") date: String
    ): Response<GetSwapAvailablityApiResponse>

    @GET("shift/slot/{slotId}")
    suspend fun getShiftSlots(
        @Path("slotId") slotId: Int,
        @Query("limit") limit: Int= 1000,
        @Query("page") page: Int = 1,
        @Query("userId") userId: String,
        @Query("date") date: String
    ): Response<GetShiftAndTimeApiResponse>

    @GET("availability/slots")
    suspend fun getAvailablitySlots(
        @Query("user_id") userId: String,
        @Query("from",encoded = true) from: String,
        @Query("to",encoded = true) to: String,
        @Query("timezone",encoded = true) timezone: String,
    ): Response<GetAvailablitySlotsApiResponse>

    @GET("availability/slots")
    suspend fun getOverrideAvailablitySlots(
        @Query("user_id") userId: String,
        @Query("date",encoded = true) from: String,
        @Query("timezone",encoded = true) timezone: String,
    ): Response<GetAvailablitySlotsApiResponse>

    @GET("shift/timecard")
    suspend fun timecardcorrectionsRequest(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
    ): Response<TimecardCorrectionRequestApiResponse>

    @GET("shift/timecard")
    suspend fun timecardcorrectionsRequests(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
        @Query("status") status: String = "requested"
    ): Response<TimecardCorrectionRequestApiResponse>

    @GET("shift/timecard")
    suspend fun timecardcorrectionsApprovedByManager(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
        @Query("status") status: String = "reviewed_by_manager"
    ): Response<TimecardCorrectionRequestApiResponse>

    @GET("shift/timecard")
    suspend fun timecardcorrectionsApprovedByPayroll(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
        @Query("status") status: String = "approved_by_payroll"
    ): Response<TimecardCorrectionRequestApiResponse>

    @GET("shift/timecard")
    suspend fun timecardcorrectionsFLRequests(
        @Query("employedId") employedId: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
        @Query("status") status: String = "requested"
    ): Response<TimecardCorrectionRequestApiResponse>

    @GET("shift/timecard")
    suspend fun timecardcorrectionsFLApprovedByManager(
        @Query("employedId") employedId: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
        @Query("status") status: String = "approved_by_manager"
    ): Response<TimecardCorrectionRequestApiResponse>

    @GET("shift/timecard")
    suspend fun timecardcorrectionsFLApprovedByPayroll(
        @Query("employedId") employedId: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
        @Query("status") status: String = "approved_by_payroll"
    ): Response<TimecardCorrectionRequestApiResponse>

    @GET("shift/timecard")
    suspend fun timecardReview(
        @Query("employedId") employedId: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100
    ): Response<TimecardCorrectionRequestApiResponse>

    @GET("shift/timecard/{id}")
    suspend fun CorrectionsRequestDetail(
        @Path("id") id: String
    ): Response<TimecardCorrectionDetailsApiResponse>

    @POST("shift/checkIn")
    suspend fun clockIN(@Body gsonObject: JsonObject): Response<ClockinApiResponse>

    @PUT("shift/checkIn/{shift_detail_id}")
    suspend fun clockINupdate(@Path("shift_detail_id") id: String, @Body gsonObject: JsonObject): Response<ClockinApiResponse>

    @POST("shift/nearer")
    suspend fun clockINNear(@Body gsonObject: JsonObject): Response<ClockinApiResponse>

    @POST("shift/checkOut")
    suspend fun clockOUT(@Body gsonObject: JsonObject): Response<ClockOutApiResponse>

    @POST("shift/break")
    suspend fun mealBreak(@Body gsonObject: JsonObject): Response<MealBreakApiResponse>

    @PUT("shift/break/{id}")
    suspend fun mealBreaks(@Path("id") break_id: String, @Body gsonObject: JsonObject) : Response<MealBreakApiResponse>

    @GET("task/tickets")
    suspend fun getMyCurrentTicket(
        @Query("currentDate",encoded = true) currentDate: String,
    ): Response<GetCurrentTicketsApiResponse>
    @GET("task/tickets")
    suspend fun getCurrentTicket(
        @Query("shiftId") shiftId: String,
        @Query("currentDate",encoded = true) currentDate: String,
        @Query("isCurrent") isCurent: String = "true"
    ): Response<GetCurrentTicketsApiResponse>

    @GET("task/tickets")
    suspend fun getCurrentTicketOnly(
        @Query("shiftId") shiftId: String,
        @Query("currentDate",encoded = true) currentDate: String,
        @Query("isCurrent") isCurent: String = "true",
        @Query("accountId") accountId: String
    ): Response<GetCurrentTicketsApiResponse>

    @GET("task/tickets")
    suspend fun getCurrentTicketOpenOnly(
        @Query("shiftId") shiftId: String,
        @Query("currentDate",encoded = true) currentDate: String,
        @Query("isCurrent") isCurent: String = "true",
        @Query("status") status: String = "open",
        @Query("accountId") accountId: String
    ): Response<GetCurrentTicketsApiResponse>

    @GET("task/tickets")
    suspend fun getCurrentTicketResolvedOnly(
        @Query("shiftId") shiftId: String,
        @Query("currentDate",encoded = true) currentDate: String,
        @Query("isCurrent") isCurent: String = "true",
        @Query("status") status: String = "resolved",
        @Query("accountId") accountId: String
    ): Response<GetCurrentTicketsApiResponse>

    @GET("task/tickets")
    suspend fun getCurrentOpenTicket(
        @Query("shiftId") shiftId: String,
        @Query("currentDate",encoded = true) currentDate: String,
        @Query("isCurent") isCurent: String = "true",
        @Query("status") status: String = "open"
    ): Response<GetCurrentTicketsApiResponse>

    @GET("task/tickets")
    suspend fun getCurrentResolvedTicket(
        @Query("shiftId") shiftId: String,
        @Query("currentDate",encoded = true) currentDate: String,
        @Query("isCurent") isCurent: String = "true",
        @Query("status") status: String = "resolved"
    ): Response<GetCurrentTicketsApiResponse>

    @GET("task/tickets")
    suspend fun getCurrentTodayTicket(
        @Query("currentDate",encoded = true) currentDate: String,
        @Query("isCurrent") isCurrent: String = "true"
    ): Response<GetCurrentTicketsApiResponse>

    @GET("task/tickets")
    suspend fun getCurrentPastTicket(
        @Query("currentDate",encoded = true) currentDate: String,
        @Query("isPast") isPast: String = "true"
    ): Response<GetCurrentTicketsApiResponse>

    @GET("task/tickets")
    suspend fun getCurrentFutureTicket(
        @Query("currentDate",encoded = true) currentDate: String,
        @Query("isFuture") isFuture: String = "true"
    ): Response<GetCurrentTicketsApiResponse>

    @GET("task/tickets/shift")
    suspend fun getCurrentTicketNew(
        @Query("shiftId") shiftId: String,
        @Query("date",encoded = true) currentDate: String,
    ): Response<GetCurrentTicketsNewApiResponse>

    @GET("shift/slot")
    suspend fun timeSheets(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
        @Query("timecard") timecard: Boolean = true,
    ): Response<TimesheetListsApiResponse>

    @GET("shift/slot")
    suspend fun timeSheetsLists(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
        @Query("timecard") timecard: Boolean = true,
        @Query("userId") userId: String
    ): Response<TimesheetListsApiResponse>

    @GET("shift/slot")
    suspend fun timeSheetsListsfilter(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
        @Query("timecard") timecard: Boolean = true,
        @Query("userId") userId: String,
        @Query("from", encoded = true) from: String,
        @Query("to", encoded = true) to: String
    ): Response<TimesheetListsApiResponse>

    @GET("shift/slot")
    suspend fun timeSheetsweeksandMonth(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
        @Query("timecard") timecard: Boolean = true,
        @Query("userId") userId: String,
        @Query("isWeek") isWeek: Boolean,
        @Query("isMonth") isMonth: Boolean,
        @Query("currentDate") currentDate: String
    ): Response<TimesheetListsApiResponse>

    @GET("shift/meal/penalty")
    suspend fun checkMealPenalty(
        @Query("shift_detail_id") shift_detail_id: String,
        @Query("current_time", encoded = true) current_time: String,
    ): Response<MealPenaltyApiResponse>

    @GET("rates/list")
    suspend fun rateLists(
        @Query("accountId") accountId: String
    ): Response<RateListsApiResponse>

    @DELETE("shift/timecard/{id}")
    suspend fun deleteTimeCard(@Path("id") id: String): Response<BaseResponse>

    @GET("shift/slot/export")
    suspend fun downloadCSV(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
        @Query("userId") userId: String
    ): Response<CSVExportApiResponse>

    @POST("config/shiftface/recognize")
    suspend fun recognize(@Body gsonObject: JsonObject): Response<FaceRecognizeApiResponse>

    @GET("shift/facetime")
    suspend fun getFacetime(
    ): Response<FacetimeApiResponse>

    @GET("team_checklist/team_checklist/{id}")
    suspend fun viewTeamcheckLists(
        @Path("id") id: String
    ): Response<TeamChecklistApiResponse>


}