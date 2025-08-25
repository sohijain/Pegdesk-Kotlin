package com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit

import com.google.gson.JsonObject
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.TicketsResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.*
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DailyKittyApiResponse
import retrofit2.Response
import retrofit2.http.*

interface InventoryModuleApi {

    @GET("inventory/item?type=asset")
    suspend fun getAssetList(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
        @Query("id") id: String? = null,
        @Query("name") name: String? = null,
        @Query("type") type: String? = null
    ): Response<ListOfAssetApiResponse>

    @GET("inventory/asset/sub/{id}")
    suspend fun getSubAssetList(
        @Path("id") id: String,
        @Query("page") pageNumber: Int,
        @Query("limit") limit: Int,
    ): Response<SubAssetListApiResponse>

    @GET("inventory/asset/sub/log/{id}")
    suspend fun getSubAssetLog(
        @Path("id") id: String,
        @Query("page") page: Int,
        @Query("limit") limit: Int
    ): Response<SubAssetViewLogApiResponse>

    @GET("inventory/location?active_status=active&isAssociated=true")
    suspend fun getAllManagerLocation(
    ): Response<AllManagerLocationResponse>

    @GET("inventory/item/names")
    suspend fun getItemNames(
    ): Response<AllItemNamesResponse>

    @GET("inventory/item/names")
    suspend fun getItemNamesNew(
        @Query("location_id") location_id: String,
    ): Response<AllItemNamesResponse>

    @POST("inventory/ticket")
    @Headers("accept-encoding: gzip, deflate, br", "accept-language: en-US,en;q=0.9")
    suspend fun createInventoryTicket(
        @Body body: JsonObject
    ): Response<TicketsResponse>

    @POST("inventory/item/bulk")
    @Headers("accept-encoding: gzip, deflate, br", "accept-language: en-US,en;q=0.9")
    suspend fun createAssets(
        @Body body: JsonObject
    ): Response<ListOfAssetApiResponse>

    @PUT("inventory/item/{id}")
    @Headers("accept-encoding: gzip, deflate, br", "accept-language: en-US,en;q=0.9")
    suspend fun updateAsset(
        @Path("id") id: String,
        @Body body: JsonObject
    ): Response<ListOfAssetApiResponse>

    @PUT("inventory/asset/sub/{id}")
    @Headers("accept-encoding: gzip, deflate, br", "accept-language: en-US,en;q=0.9")
    suspend fun updateAssetStock(
        @Path("id") id: String,
        @Body body: JsonObject
    ): Response<BaseResponse>
//inventory/monthly_summary?targetMonth=\(year)-\(month)&accountId=\(jobId)"

    @GET("inventory/monthly_summary")
    suspend fun getMonthlySummary(
        @Query("targetMonth") targetMonth: String,
        @Query("accountId") accountId: String,
    ): Response<GetMonthlySummaryResponse>
//https://dev-api.pegdesk.com/api/v1/inventory/monthly_summary/bulk_summary

    @PUT("inventory/monthly_summary/bulk_summary")
    @Headers("accept-encoding: gzip, deflate, br", "accept-language: en-US,en;q=0.9")
    suspend fun AddMonthlySummary(
        @Body body: JsonObject
    ): Response<ListOfAssetApiResponse>

    //https://dev-api.pegdesk.com/api/v1/inventory/monthly_summary/summary_details?account_id=3430&year=2024
    @GET("inventory/monthly_summary/summary_details")
    suspend fun getMonthlySummaryDetail(
        @Query("year") year: String,
        @Query("account_id") accountId: String,
    ): Response<GetMonthlySummaryDetailResponse>

    @PUT("inventory/monthly_summary/bulk_summary")
    @Headers("accept-encoding: gzip, deflate, br", "accept-language: en-US,en;q=0.9")
    suspend fun updateMonthlySummary(
        @Body body: JsonObject
    ): Response<GetMonthlySummaryDetailResponse>

}