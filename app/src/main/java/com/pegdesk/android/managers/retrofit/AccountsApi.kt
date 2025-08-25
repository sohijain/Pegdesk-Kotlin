package com.pegdesk.android.managers.retrofit

import com.pegdesk.android.model.response.FrontLineJobsResponse
import com.pegdesk.android.model.response.ScheduleResponse
import com.pegdesk.android.model.response.User
import com.pegdesk.android.model.retrofit.AccountInspectionConfigResponse
import com.pegdesk.android.model.retrofit.AccountsResponse
import com.pegdesk.android.model.retrofit.AcountUsersConfigResponse
import com.pegdesk.android.model.retrofit.ConfigCountResponse
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.repository.com.pegdesk.android.model.response.UserData
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.*
//Changes done by sohil -- from forms audit base url dev env
const val V2API="https://qa-node.pegdesk.com/api/v2/"
//const val V2API="https://dev-api.pegdesk.com/api/v2/"
interface AccountsApi {
    @GET("accounts/count")
    suspend fun getConfigCount(): Response<ConfigCountResponse>


    @GET("users/list")
    suspend fun getAllUsers():Response<UserItem>

    @GET("accounts/get_all_account/account_mode")
    suspend fun getAllAccounts(@Query("mode") mode : String, @Query("sync_date") syncDate: String?): Response<AccountsResponse>

    @GET("accounts/accountuser_config")
    fun getAccountUsersConfig(@Query("mode") mode : String,@Query("page") page : Int,@Query("rows") perPage : Int,@Query("sync_date") syncDate: String?): Call<AcountUsersConfigResponse>

    @GET("accounts/accountinspection_config")
    suspend fun getAccountInspectionsConfig(@Query("mode") mode : String,@Query("page") page : Int,@Query("rows") perPage : Int,@Query("sync_date") syncDate: String?): Response<AccountInspectionConfigResponse>

    @GET("accounts/{id}/account_users_info")
    suspend fun getAccountUsersInfo(@Path("id") accountId: String): Response<AcountUsersConfigResponse>


    @GET("frontlines/{id}")
    suspend fun  getFrontLineJobs(@Path("id")userId:String):Response<FrontLineJobsResponse>

    @GET("areas/my_schedule")
    suspend fun getSchedule(@Query("page")page: Int =1,@Query("size")size:Int=10,@Query("account_id")accountId: String):Response<ScheduleResponse>


}