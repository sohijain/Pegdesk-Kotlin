package com.pegdesk.android.managers.retrofit

import com.pegdesk.android.model.retrofit.UserModesResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.OwnerUserIdAcccountApiResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface UserApi {

    @GET("users/get_all_usermode")
    suspend fun getAllUserModes(@Query("mode") mode : String, @Query("sync_date") syncDate: String?):Response<UserModesResponse>
    @GET("users/account/{id}")
    suspend fun checkOwnerUserId(@Path("id") id: String): Response<OwnerUserIdAcccountApiResponse>

}