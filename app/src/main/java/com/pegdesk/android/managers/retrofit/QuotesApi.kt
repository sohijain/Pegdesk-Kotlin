package com.pegdesk.android.managers.retrofit

import com.google.gson.JsonObject
import com.pegdesk.android.model.retrofit.PresignUrlsResponse
import com.pegdesk.android.model.retrofit.QuoteResponse
import com.pegdesk.android.model.retrofit.QuotesUserInfoResponse
import retrofit2.Response
import retrofit2.http.*

interface QuotesApi {

    @GET("quotes/user_info")
    suspend fun fetchCustomerInfoFromQuotes(
        @Query("account_id")id:String
    ): Response<QuotesUserInfoResponse>


    @POST("quotes")
    suspend fun createQuote(
        @Body body: JsonObject
    ): Response<QuoteResponse>

    @PUT("quotes/{id}")
    suspend fun editQuote(
        @Path("id")id:String,
        @Body body: JsonObject
    ): Response<QuoteResponse>

    @PATCH("quotes/{id}/presigned_photo_url")
    suspend fun getPresignURLsWithQuoteId(@Path("id")id:String, @Body body:JsonObject
    ): Response<PresignUrlsResponse>
}