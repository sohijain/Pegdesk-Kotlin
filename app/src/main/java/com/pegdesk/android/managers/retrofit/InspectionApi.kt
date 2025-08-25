package com.pegdesk.android.managers.retrofit

import com.app.immortal.models.CHICheckApiResponse
import com.google.gson.JsonObject
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.gson.*
import com.pegdesk.android.model.response.InspectionScheduleResponse
import com.pegdesk.android.model.response.InspectionScheudleDetailResposne
import com.pegdesk.android.model.response.LatestInspectionPerformResponse
import com.pegdesk.android.model.retrofit.AccountInspectionFormResponse
import com.pegdesk.android.model.retrofit.FeedbackResponse
import com.pegdesk.android.model.retrofit.InspectionsResponse
import com.pegdesk.android.model.retrofit.PresignUrlsResponse
import com.pegdesk.android.model.retrofit.inner.CriteriaItem
import com.pegdesk.android.repository.com.pegdesk.android.model.response.QuizeFeedbackApiResponse
import kotlinx.coroutines.Deferred
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface InspectionApi {

    @GET("inspections/user_inspection")
    suspend fun getAllInspections(
        @Query("page") pageNumber: Int,
        @Query("inspection_no_of_rows") noOfRows: Int,
        @Query("mode") mode: String,
        @Query("column_name") columnName: String?,
        @Query("sort") sort: String?,
        @Query("status") filterTypeKey: String?,
        @Query("from", encoded = false) fromTzDate: String?,
        @Query("to", encoded = false) toTzDate: String?,
        @Query("account_id") selectedJobId: String?,
        @Query("inspection_id") inspectionId: String?
    ): Response<InspectionsResponse>

    @GET("inspections")
    suspend fun getAllSuperAdminInspections(
        @Query("page") pageNumber: Int,
        @Query("inspection_no_of_rows") noOfRows: Int,
        @Query("mode") mode: String,
        @Query("column_name") columnName: String?,
        @Query("sort") sort: String?,
        @Query("status") filterTypeKey: String?,
        @Query("from") fromTzDate: String?,
        @Query("to") toTzDate: String?,
        @Query("account_id") selectedJobId: String?,
        @Query("inspection_id") inspectionId: String?
    ): Response<InspectionsResponse>

    @GET("inspections")
    suspend fun getAllSuperAdminMyInspections(
        @Query("page") pageNumber: Int,
        @Query("inspection_no_of_rows") noOfRows: Int,
        @Query("mode") mode: String,
        @Query("column_name") columnName: String?,
        @Query("sort") sort: String?,
        @Query("status") filterTypeKey: String?,
        @Query("from") fromTzDate: String?,
        @Query("to") toTzDate: String?,
        @Query("account_id") selectedJobId: String?,
        @Query("inspection_id") inspectionId: String?,
        @Query("inspection_info")inspectionInfo:String?
    ): Response<InspectionsResponse>


    @GET("inspections/user_inspection")
    suspend fun getAllMyInspections(
        @Query("page") pageNumber: Int,
        @Query("inspection_no_of_rows") noOfRows: Int,
        @Query("mode") mode: String,
        @Query("column_name") columnName: String?,
        @Query("sort") sort: String?,
        @Query("status") filterTypeKey: String?,
        @Query("from", encoded = false) fromTzDate: String?,
        @Query("to", encoded = false) toTzDate: String?,
        @Query("account_id") selectedJobId: String?,
        @Query("inspection_id") inspectionId: String?,
        @Query("inspection_info")inspectionInfo:String?

    ): Response<InspectionsResponse>

    @GET("inspections/pending_inspection")
    suspend fun getAllPendingInspections(
        @Query("page") pageNumber: Int,
        @Query("inspection_no_of_rows") noOfRows: Int,
        @Query("mode") mode: String,
        @Query("column_name") columnName: String?,
        @Query("sort") sort: String?,
        @Query("status") filterTypeKey: String?,
        @Query("from") fromTzDate: String?,
        @Query("to") toTzDate: String?,
        @Query("account_id") selectedJobId: String?,
        @Query("inspection_id") inspectionId: String?,
        @Query("inspection_info")inspectionInfo:String?
    ): Response<InspectionsResponse>



    @GET("inspections/{id}")
    suspend fun getInspectionsDetail(@Path("id") id: String): Response<com.pegdesk.android.model.retrofit.InspectionDetailResponse>


    @GET("inspections/account_inspection")
    suspend fun getAccountInspectionFromAccount(
        @Query("account_id") account_id: String,
        @Query("mode") mode: String
    ): Response<AccountInspectionFormResponse>


    @Headers("accept-encoding: gzip, deflate, br", "accept-language: en-US,en;q=0.9")
    @POST("inspections")
    suspend fun submitInpectionForm(@Body body: JsonObject): Response<com.pegdesk.android.model.retrofit.InspectionDetailResponse>

    @DELETE("inspections/{id}")
    suspend fun deleteForm(@Path("id") id: String): Response<BaseResponse>


    @Headers("accept-encoding: gzip, deflate, br", "accept-language: en-US,en;q=0.9")
    @PUT("inspections/{id}")
    suspend fun updateInspection(
        @Path("id") id: String,
        @Body body: JsonObject
    ): Response<com.pegdesk.android.model.retrofit.InspectionDetailResponse>

    @GET("inspections/latest_inspections")
    suspend fun getLatestInspectionForm(@Query("inspection_form_id")inspection_form_id:String,
                                        @Query("mode")mode:String,
                                        @Query("account_id")account_id:String):Response<LatestInspectionPerformResponse>

    @POST("inspections/feedback")
    suspend fun addFeedback(@Body body: JsonObject): Response<FeedbackResponse>


    @PATCH("line_items/{id}/presigned_photo_url")
    suspend fun getPresignURLsWithLineId(
        @Path("id") id: String, @Body body: JsonObject
    ): Response<PresignUrlsResponse>

  @PATCH("inspections/{id}/presigned_photo_url")
    suspend fun getPresignURLsReviewNotes(
      @Path("id") id: String, @Body body: JsonObject
    ): Response<PresignUrlsResponse>

    @GET("criteria")
    suspend fun getCriteria(@Query("hide")hide:Boolean):Response<CriteriaItem>

    @GET("schedules/events")
    suspend fun getInspectionSchedule(
    @Query("from", encoded = false) fromTzDate: String?,
    @Query("to", encoded = false) toTzDate: String?):Response<InspectionScheduleResponse>


    @GET("schedules/{id}")
    suspend fun getScheduleEventsDetails(
        @Path("id")id: String):Response<InspectionScheudleDetailResposne>

    @GET("chi_survey/check")
    suspend fun chiCheck() : Response<CHICheckApiResponse>

    @GET("inspections/feedback_quiz")
    suspend fun quizeFeedback(
        @Query("type") type: String = "attestation",
        @Query("language") language: String = "en"
    ) : Response<QuizeFeedbackApiResponse>

    @GET("inspections/feedback_quiz")
    suspend fun quizeFeedbackSpanish(
        @Query("type") type: String = "attestation",
        @Query("language") language: String = "es"
    ) : Response<QuizeFeedbackApiResponse>


}