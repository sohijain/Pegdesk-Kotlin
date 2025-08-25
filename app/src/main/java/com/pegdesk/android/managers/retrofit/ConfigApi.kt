package com.pegdesk.android.managers.retrofit

import com.pegdesk.android.model.response.BoxesResponse
import com.pegdesk.android.model.response.DepartmentResponse
import com.pegdesk.android.model.response.ItemsResponse
import com.pegdesk.android.model.retrofit.CategoriesResponse
import com.pegdesk.android.model.retrofit.CriteriaResposne
import com.pegdesk.android.model.retrofit.CrownStatusResponse
import com.pegdesk.android.model.retrofit.RatingTypesResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ConfigurationResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface ConfigApi {
    @GET("categories")
    suspend fun getAllCategories(
        @Query("sync_date") syncDate: String?
    ): Response<CategoriesResponse>

    @GET("rating_types")
    suspend fun getAllRatingTypes(
        @Query("sync_date") syncDate: String?
    ): Response<RatingTypesResponse>

    @GET("criteria")
    suspend fun getCriteria( @Query("sync_date") syncDate: String?,@Query("hide")hide:Boolean):Response<CriteriaResposne>

    @GET("inspections/account_owner")
    suspend fun getCrownStatus():Response<CrownStatusResponse>

    @GET("inventory/item/names")
    suspend fun getItems():Response<ItemsResponse>

    @GET("inventory/item/names")
    suspend fun getItemsOs1(@Query("os1")os1:Boolean): Response<ItemsResponse>

    @GET("inventory/box/names")
    suspend fun getBoxes():Response<BoxesResponse>






}
