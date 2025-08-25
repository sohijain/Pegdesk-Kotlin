package com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pegdesk.android.model.response.*
import com.pegdesk.android.model.retrofit.*
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetCleaningWorkerListResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetCompanyListsApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetJobsListsApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.CleaningWorkerResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.TeamCheckListSupervisorResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.TeamChecklistLogApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.TeamChecklistLogResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.TeamChecklistResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.TeamManagerCheckListResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.TrainingLogListResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.UserListResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.*
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.*
import org.json.JSONArray
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.BuildingProfileApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CollectionSpecialistApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DailyKittyApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.JobCardApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.JobCardData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.PerformanceApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.PerformanceApiResponseOne
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.PerformanceQuestionApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.RequestFormApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SelfAuditApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SelfAuditData
import retrofit2.Response
import retrofit2.http.*

interface TeamManagementApi {

    @POST("team_checklist/log")
    @Headers("accept-encoding: gzip, deflate, br", "accept-language: en-US,en;q=0.9")
    suspend fun createTeamCheckListLog(
        @Body body: JsonObject
    ): Response<TeamChecklistLogResponse>

    @GET("team_checklist/log")
    suspend fun getAllTeamCheckLog(
        @Query("page") pageNumber: Int,
        @Query("limit") limit: Int,
        /* @Query("order") order: String,
         @Query("orderBy") orderBy: String,
                 @Query("sync_date") sync_date :String?,
         */
    ): Response<TeamChecklistLogApiResponse>

    //roles:admin
    //roles:superadmin
    //roles:user
    //accountId:343
    //activeStatus:active
    //leaveManagers:true
    //accountId:1
    //sync_date:2023-10-11
    // manager:true
    //supervisor:true
    //employee:true

    @GET("users/list")
    suspend fun getAllUsers(
        @Query("manager") manager: Boolean,
        @Query("sync_date") syncDate: String? = null
    ): Response<UserListResponse>

    @GET("users/list?roles=admin&roles=superadmin&roles=requestor&roles=user&roles=inspector&roles=frontline")
    suspend fun getAllTypeUsers(
    ): Response<UserListResponse>

    @PUT("team_checklist/log")
    @Headers("accept-encoding: gzip, deflate, br", "accept-language: en-US,en;q=0.9")
    suspend fun updateCheckListLog(
        @Body body: JsonObject
    ): Response<TeamChecklistLogResponse>

    @GET("accounts/list")
    suspend fun getAccount(@Query("companyId")companyId:String?=null
    ): Response<GetJobsListsApiResponse>

    @GET("accounts/list")
    suspend fun getAccount1(
        @Query("sync_date") syncDate: String? = null
    ): Response<GetAllJob>

    @GET("companies/list")
    suspend fun getCompanies(
        @Query("sync_date") syncDate: String? = null
    ): Response<CompanyListResponse>

    @GET("companies/list")
    suspend fun getCustomer(@Query("accountId") accountId: String? = null): Response<CompanyListResponse>

    @GET("users/list")
    suspend fun getCleaningWorkers1(
        @Query("roles") roles: String,
        @Query("sync_date") syncDate: String? = null
    ): Response<UserListResponse>

    @GET("users/list")
    suspend fun getSupervisor(
        @Query("supervisor") supervisor: Boolean,
    ): Response<UserListResponse>

    @GET("users/list")
    suspend fun getAssignedTo(
        @Query("accountId") accountId: String,
    ): Response<UserListResponse>

    @GET("accounts/{id}/account_users_info")
    suspend fun getAssignedToEdit(
        @Path("id") accountId: String,
    ): Response<EditTicketAssignToApiResponse>

    @GET("users/list")
    suspend fun getAllEmployees(
        @Query("roles") roles: String,
        @Query("sync_date") syncDate: String? = null
    ): Response<UserListResponse>

    @GET("users/list")
    suspend fun getAllConductedByList(@Query("accountId") accountId: String): Response<UserListResponse>

    @POST("team_checklist/team_checklist")
    @Headers("accept-encoding: gzip, deflate, br", "accept-language: en-US,en;q=0.9")
    suspend fun createTeamCheckList(
        @Body body: JsonObject
    ): Response<TeamChecklistResponse>

    @PUT("team_checklist/team_checklist")
    @Headers("accept-encoding: gzip, deflate, br", "accept-language: en-US,en;q=0.9")
    suspend fun updateTeamCheckList(
        @Body body: JsonObject
    ): Response<TeamChecklistResponse>

    @GET("team_checklist/team_checklist")
    suspend fun getTeamChecklist(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
    ): Response<TeamChecklistResponse>

    @GET("team_checklist/manager_summary")
    suspend fun getTeamManagerChecklist(
        @Query("limit") limit: Int,
        @Query("page") page: Int,
    ): Response<TeamManagerCheckListResponse>

    @GET("team_checklist/supervisor_summary")
    suspend fun getTeamSupervisorChecklist(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
    ): Response<TeamCheckListSupervisorResponse>

    @POST("team_checklist/manager_summary")
    @Headers("accept-encoding: gzip, deflate, br", "accept-language: en-US,en;q=0.9")
    suspend fun createTeamCheckListManager(
        @Body body: JsonObject
    ): Response<TeamManagerCheckListResponse>

    @POST("team_checklist/supervisor_summary")
    @Headers("accept-encoding: gzip, deflate, br", "accept-language: en-US,en;q=0.9")
    suspend fun createTeamCheckListSupervisor(
        @Body body: JsonObject
    ): Response<TeamCheckListSupervisorResponse>

    @PUT("team_checklist/supervisor_summary")
    @Headers("accept-encoding: gzip, deflate, br", "accept-language: en-US,en;q=0.9")
    suspend fun updateTeamCheckListSupervisor(
        @Body body: JsonObject
    ): Response<TeamCheckListSupervisorResponse>

    @PUT("team_checklist/manager_summary")
    @Headers("accept-encoding: gzip, deflate, br", "accept-language: en-US,en;q=0.9")
    suspend fun updateCheckListManager(
        @Body body: JsonObject
    ): Response<TeamManagerCheckListResponse>


    @GET("team_checklist/training_log")
    suspend fun getTrainingLogList(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
    ): Response<TrainingLogListResponse>

    @GET("team_checklist/training_log")
    suspend fun getTrainingLogList1(
        @Query("sync_date") sync_date: String?,
    ): Response<TrainingLogListResponse>

    @POST("team_checklist/training_log")
    @Headers("accept-encoding: gzip, deflate, br", "accept-language: en-US,en;q=0.9")
    suspend fun createTrainingLogList(
        @Body body: JsonObject
    ): Response<TrainingLogListResponse>

    @PUT("team_checklist/training_log")
    @Headers("accept-encoding: gzip, deflate, br", "accept-language: en-US,en;q=0.9")
    suspend fun updateTrainingLog(
        @Body body: JsonObject
    ): Response<TrainingLogListResponse>

    @GET("logbookform/frequency_log")
    suspend fun getLogBookRestroomList(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
    ): Response<LogbookRestroomApiResponse>

    @POST("logbookform/frequency_log")
    @Headers("accept-encoding: gzip, deflate, br", "accept-language: en-US,en;q=0.9")
    suspend fun createLogbookRestroom(
        @Body body: JsonObject
    ): Response<LogbookRestroomApiResponse>

    @PUT("logbookform/frequency_log")
    @Headers("accept-encoding: gzip, deflate, br", "accept-language: en-US,en;q=0.9")
    suspend fun updateLogbookRestroom(
        @Body body: JsonObject
    ): Response<LogbookRestroomApiResponse>

    @GET("buildingprofile/building_profile")
    suspend fun getBuildingProfileList(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
    ): Response<BuildingProfileApiResponse>

    @POST("buildingprofile/building_profile")
    suspend fun createBuildingProfile(
        @Body body: JsonObject
    ): Response<BuildingProfileApiResponse>

    @PUT("buildingprofile/building_profile")
    suspend fun updateBuildingProfile(
        @Body body: JsonObject
    ): Response<BuildingProfileApiResponse>


    @GET("schedules/ticket")
    suspend fun getDeepCleanList(
        @Query("orderBy") orderBy: String,
        @Query("isForm") isForm: Boolean,
        @Query("page") page: Int,
        @Query("limit") limit: Int
    ): Response<DeepCleanListApiResponse>

    @GET("schedules/ticket/chart")
    suspend fun getDeepCleanMainChartList(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
        @Query("year") year: String
    ): Response<DeepCleanMainChartListApiResponse>

    @GET("schedules/ticket/chart")
    suspend fun getDeepCleanMainChartList(
        @Query("page") page: Int,
        @Query("limit") limit: Int
    ): Response<DeepCleanMainChartListApiResponse>

    @GET("schedules/ticket/{id}")
    suspend fun getDeepCleanTicketList(
        @Path("id") id: Int,
        @Query("status") status: String,
        @Query("page") page: Int,
        @Query("ticket_no_of_rows") limit: Int
    ): Response<DeepCleanTicketListApiResponse>

    @GET("schedules/tickets/ticket/{id}")
    suspend fun getDeepCleanTicketPreview(
        @Path("id") id: Int
    ): Response<DeepCleanTicketPreviewApiResponse>

    @GET("schedules/check?schedule=")
    suspend fun getOccurence(
        @Query("schedule") scheduleJsonString: String
    ): Response<ScheduleOccurrenceTicketApiResponse>

    @POST("schedules/ticket")
    suspend fun createNewTicketDeepClean(
        @Body body: JsonObject
    ): Response<CreateNewTicketDeepCleanApiResponse>

    @PUT("tickets/{id}")
    suspend fun updateNewTicketDeepClean(
        @Path("id") id: String,
        @Body body: JsonObject
    ): Response<UpdateNewTicketDeepCleanApiResponse>

    @PUT("tickets/{id}/resolve_ticket")
    suspend fun createDeepPreview(
        @Path("id") id: String,
        @Body body: JsonObject
    ): Response<DeepCleanPreviewApiResponse>

    @GET("tagmodule/requestform")
    suspend fun getRequestFormList(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
    ): Response<RequestFormApiResponse>

    @POST("tagmodule/requestform")
    @Headers("accept-encoding: gzip, deflate, br", "accept-language: en-US,en;q=0.9")
    suspend fun createRequestFormList(
        @Body body: JsonObject
    ): Response<RequestFormApiResponse>

    @PUT("tagmodule/requestform")
    @Headers("accept-encoding: gzip, deflate, br", "accept-language: en-US,en;q=0.9")
    suspend fun updateRequestFormList(
        @Body body: JsonObject
    ): Response<RequestFormApiResponse>

    @DELETE("tickets/{id}")
    suspend fun deleteDeepCleanTicket(
        @Path("id") id: Int
    ): Response<DeepCleanDeleteTicketApiResponse>

    @GET("inventory_module/dailykitlog")
    suspend fun getDailyKittyList(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
    ): Response<DailyKittyApiResponse>

    @POST("inventory_module/dailykitlog")
    @Headers("accept-encoding: gzip, deflate, br", "accept-language: en-US,en;q=0.9")
    suspend fun createDailyKitty(
        @Body body: JsonObject
    ): Response<DailyKittyApiResponse>

    @PUT("inventory_module/dailykitlog")
    suspend fun updateDailyKitty(
        @Body body: JsonObject
    ): Response<DailyKittyApiResponse>


    @GET("buildingprofile/jobcardmaps")
    suspend fun getJobCardList(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
    ): Response<JobCardApiResponse>
    @GET("audit/self")
    suspend fun getSelfAuditList(
        @Query("from_date") fromDate: String,
        @Query("to_date") toDate: String,
        @Query("order") order: String,
        @Query("page") page:Int,
        @Query("limit") limit:Int,
    ): Response<SelfAuditApiResponse>

    @GET("audit/self")
    suspend fun getSelfAuditListwithOutDates(
        @Query("order") order: String,
        @Query("page") page:Int,
        @Query("limit") limit:Int,
    ): Response<SelfAuditApiResponse>

    @GET("audit/self/{id}")
    suspend fun getSelfAuditData(
        @Path("id") id: String
    ): Response<SelfAuditApiResponse>


    @GET("audit/self/questions")
    suspend fun getCollectionSpecialist(): Response<CollectionSpecialistApiResponse>

    @POST("audit/self")
    suspend fun createSelfAudit(@Body body: JsonObject) : Response<SelfAuditApiResponse>

    @PUT("audit/self")
    suspend fun updateSelfAudit(@Body body: JsonObject):Response<SelfAuditApiResponse>

   @POST("buildingprofile/jobcardmaps")
   suspend fun createJobCards(@Body body: JsonObject):Response<JobCardApiResponse>

   @PUT("buildingprofile/jobcardmaps")
   suspend fun updateJobCard(@Body body: JsonObject):Response<JobCardApiResponse>


    @GET("audit/items/questions")
    suspend fun getQuestionList(
    ): Response<PerformanceQuestionApiResponse>

    @POST("audit/items")
    suspend fun createQuestionList(
        @Body questionData: JsonObject
    ): Response<PerformanceQuestionApiResponse>

    @PUT("audit/items")
    suspend fun updateQuestionList(
        @Body questionData: JsonObject
    ): Response<PerformanceQuestionApiResponse>


    @GET("audit/items/")
    suspend fun getPerformanceList(
        @Query("order") order: String,
        @Query("orderBy") orderBy: String,
        @Query("page") page: Int,
        @Query("limit") limit: Int,
    ): Response<PerformanceApiResponse>

    @GET("audit/items/")
    suspend fun getPerformanceListFromToDate(
        @Query("from_date") fromDate: String,
        @Query("to_date") toDate: String,
        @Query("order") order: String,
        @Query("orderBy") orderBy: String,
        @Query("page") page: Int,
        @Query("limit") limit: Int,
    ): Response<PerformanceApiResponse>

    @GET("audit/items/{id}")
    suspend fun getPerformanceListGetOne(
        @Path("id") id: Int
    ): Response<PerformanceApiResponseOne>
    @GET("users/list?roles=admin&roles=superadmin&roles=requestor&roles=inspector&roles=frontline")
    suspend fun getAllEmployeeSafetyForms(
    ): Response<UserListResponse>

}