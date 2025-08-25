package com.pegdesk.android.managers.retrofit

import com.app.immortal.models.CHICheckApiResponse
import com.google.gson.JsonObject
import com.pegdesk.android.model.gson.UpdatePaswordDataResponse
import com.pegdesk.android.model.response.*
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CHISurveyApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ConfigurationResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.OwnerUserIdAcccountApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.VerifyApiResponse
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.*

interface AuthApi {
    @POST("users/sign_in")
    suspend fun login(@Body userModel: UserModel): Response<LoginApiResponse>

    @POST("users/password")
    suspend fun forgotPassword(@Body forgotPassModel: ForgotPassModel): Response<ForgotPasswordModel>

    @GET("configuration")
    suspend fun getConfiguration( @Query("android_version") android_version: String?):Response<ConfigurationResponse>

    @POST("users/refresh_token")
    fun refreshToken(@Header("x-refreshtoken") refershToken: String): Call<LoginApiResponse>

    @PUT("users/update_password")
    suspend fun updatePassword(@Body resetPassword: ResetPassword):Response<UpdatePaswordDataResponse>

    @POST("accounts/chi_survey")
    suspend fun chisurvey(@Body gsonObject: JsonObject): Response<CHISurveyApiResponse>

    @POST("users/verify_mfa")
    suspend fun verifyOTP(@Body gsonObject: JsonObject): Response<LoginApiResponse>

    @POST("users/resend_otp")
    suspend fun resendOTP(@Body gsonObject: JsonObject): Response<VerifyApiResponse>


//    @GET("chi_survey/check")
//    suspend fun chiCheck() : Response<CHICheckApiResponse>

}