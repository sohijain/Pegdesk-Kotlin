package com.pegdesk.android.managers

import android.content.Context
import android.content.ContextWrapper
import com.app.immortal.models.CHICheckApiResponse
import com.app.immortal.models.ClockinApiResponse
import com.app.immortal.models.FaceRecognizeApiResponse
import com.app.immortal.models.GetFrontlineUserApiResponse
import com.app.immortal.models.GetOneSwapRequestApiResponse
import com.app.immortal.models.MealPenaltyApiResponse
import com.app.immortal.models.NotificationApiResponse
import com.app.immortal.models.PayrollFrontlineUserApiResponse
import com.app.immortal.models.RateListsApiResponse
import com.app.immortal.models.TimecardCorrectionDetailsApiResponse
import com.app.immortal.models.TimecardCorrectionRequestApiResponse
import com.app.immortal.models.TimesheetListsApiResponse
import com.chuckerteam.chucker.api.ChuckerCollector
import com.chuckerteam.chucker.api.ChuckerInterceptor
import com.chuckerteam.chucker.api.RetentionManager
import com.google.gson.GsonBuilder
import com.jakewharton.retrofit2.adapter.kotlin.coroutines.CoroutineCallAdapterFactory
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.managers.retrofit.*
import com.pegdesk.android.model.deserializer.TicketItemDeserializer
import com.pegdesk.android.model.gson.*
import com.pegdesk.android.model.response.LoginApiResponse
import com.pegdesk.android.model.retrofit.HistoryResponse
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit.*
import com.pegdesk.android.repository.com.pegdesk.android.model.response.*
import com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit.AvailabilityApi
import com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit.CreateShiftApi
import com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit.LeaveApi
import com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit.NotificationApi
import com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit.OverrideAvailabilityApi
import com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit.PayrollFrontlineApi
import com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit.PayrollFrontlineUserApi
import com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit.PresignImageApi
import com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit.TaskApi
import com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit.ScheduleApi
import com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit.ShiftApi
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CHISurveyApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CSVExportApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ClockOutApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CreateShiftApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.DeleteLeaveApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.DeleteShiftApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.EditShiftApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.FrontlineMyshiftsApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetAllLeaveApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetAllShiftApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetAllSwapListApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetAvailabilityApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetAvailablityApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetCurrentTicketsApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetJobsListsApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetLeaveDetailsApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetOverrideAvailabilityRequestApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetShiftAndTimeApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetShiftListApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetShiftListBasedOnIDApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetShiftScheduleDetailsApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetSubTaskApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetUserListsApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.MealBreakApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.PayrollSubTaskTicktsApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.PresignedApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.QuizeFeedbackApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ReadNotificationApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ShiftCheckApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ShiftUserDetailsApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.UpdateShiftApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.UpdateTimeCardApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.LeaveApprovedApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.NewLeaveApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.OverrideApprovedApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.PayrollFrontlineApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.PayrollFrontlineSubTaskApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.ShiftApprovedApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.UserApiResponse
import com.pegdesk.android.utils.PegLog
import com.resmed.mynight.managers.utils.ConnectivityInterceptor
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit


class RetrofitManager(context: Context) : ContextWrapper(context) {

    companion object {
        private var INSTANCE: RetrofitManager? = null
        private lateinit var defaultRetrofit: Retrofit
        private var userRetrofit: Retrofit? = null
        private var userRetrofitV2: Retrofit? = null
        private lateinit var frontlineRetrofit: Retrofit
        private lateinit var versionTwoAccountRetrofit :Retrofit

        private var payrollRetrofit: Retrofit? = null

        private var preSign: Retrofit? = null

        fun getInstance(context: Context): RetrofitManager {
            if (INSTANCE == null) {
                initManager(context)

            }
            return INSTANCE!!
        }


        fun getChucker(context: Context): ChuckerInterceptor {

            val chuckerCollector = ChuckerCollector(
                context = context,
                // Toggles visibility of the push notification
                showNotification = true,
                // Allows to customize the retention period of collected data
                retentionPeriod = RetentionManager.Period.ONE_HOUR
            )

            return ChuckerInterceptor.Builder(context)
                // The previously created Collector
                .collector(chuckerCollector)
                // The max body content length in bytes, after this responses will be truncated.
                .maxContentLength(250_000L)
                // List of headers to replace with ** in the Chucker UI
                //.redactHeaders("x-api-key", "Bearer", "Authorization")
                // Read the whole response body even when the client does not consume the response completely.
                // This is useful in case of parsing errors or when the response body
                // is closed before being read like in Retrofit with Void and Unit types.
                .alwaysReadResponseBody(true)
                // Use decoder when processing request and response bodies. When multiple decoders are installed they
                // are applied in an order they were added.
                // Controls Android shortcut creation. Available in SNAPSHOTS versions only at the moment
                .build()
        }


        private fun initManager(context: Context) {
            INSTANCE = RetrofitManager(context)

            val interceptor = Interceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json;charset=utf-8")
                    .header("Accept-Encoding", "gzip, deflate")
                   /* .header(  //CHI survey no auth token, so that's why adding header.
                        "authorization",
                        "bearer ${
                            SharedPrefManager.getInstance(context)
                                .getPreference(PegDeskConstants.ACCESS_TOKEN) ?: ""
                        }"
                    )*/
                    .build()

                chain.proceed(request)
            }

            val httpClient: OkHttpClient.Builder =
                OkHttpClient.Builder().addInterceptor(interceptor)
                    .addInterceptor(ConnectivityInterceptor(context))
                    .writeTimeout(400, TimeUnit.SECONDS)
                    .connectTimeout(400, TimeUnit.SECONDS)
                    .readTimeout(400, TimeUnit.SECONDS)

            // if (!PegDeskEnv.PROD_MODE.equals(context.getString(R.string.environment))) {
            // Create the Interceptor
            val logInterceptor = HttpLoggingInterceptor()
            logInterceptor.level = HttpLoggingInterceptor.Level.BODY
            httpClient.addInterceptor(logInterceptor)
            httpClient.addInterceptor(getChucker(context))
            //  }


            val gsonBuilder = GsonBuilder()
            gsonBuilder.setLenient()

                .registerTypeAdapter(
                    LoginApiResponse::class.java,
                    LoginApiResponse.LoginApiDeserializer()
                )
            val gson = gsonBuilder.create()

            
            defaultRetrofit = Retrofit.Builder()
                .baseUrl(context.getString(R.string.base_url))
                .addConverterFactory(GsonConverterFactory.create(gson))
                .addCallAdapterFactory(CoroutineCallAdapterFactory())
                .client(httpClient.build())
                .build()


        }
    }

    fun getFrontLineRetrofit(): Retrofit {


        val interceptor = Interceptor { chain ->
            val request = chain.request().newBuilder()
                .header("Accept", "application/json")
                .header("Content-Type", "application/json;charset=utf-8")
                .header("Accept-Encoding", "gzip, deflate")
                .header(
                    "authorization",
                    "bearer ${
                        SharedPrefManager.getInstance(baseContext)
                            .getPreference(PegDeskConstants.ACCESS_TOKEN) ?: ""
                    }"
                )
                .build()

            chain.proceed(request)
        }

        val httpClient: OkHttpClient.Builder =
            OkHttpClient.Builder().addInterceptor(interceptor)
                .addInterceptor(ConnectivityInterceptor(baseContext))
                .writeTimeout(400,TimeUnit.SECONDS)
                .connectTimeout(400, TimeUnit.SECONDS)
                .readTimeout(400, TimeUnit.SECONDS);

      //  if (!PegDeskEnv.PROD_MODE.equals(baseContext.getString(R.string.environment))) {


            // Create the Interceptor
            val logInterceptor = HttpLoggingInterceptor()
            logInterceptor.level = HttpLoggingInterceptor.Level.BODY
            httpClient.addInterceptor(logInterceptor)
            httpClient.addInterceptor(getChucker(baseContext))

     //   }
        val gsonBuilder = GsonBuilder()
        gsonBuilder.setLenient()
        val gson = gsonBuilder.registerTypeAdapter(
            HistoryResponse::class.java,
            HistoryResponse.HistoryResponseDeserializer()
        ).create()

        frontlineRetrofit = Retrofit.Builder()
            .baseUrl(baseContext.getString(R.string.frontline_url))
            .addCallAdapterFactory(CoroutineCallAdapterFactory())
            .addConverterFactory(GsonConverterFactory.create(gson))
            .client(httpClient.build())
            .build()
        return frontlineRetrofit

    }


    fun getVersionTwoAccountRetrofit(): Retrofit {


        val interceptor = Interceptor { chain ->
            val request = chain.request().newBuilder()
                .header("Accept", "application/json")
                .header("Content-Type", "application/json;charset=utf-8")
                .header("Accept-Encoding", "gzip, deflate")
                .header(
                    "authorization",
                    "bearer ${
                        SharedPrefManager.getInstance(baseContext)
                            .getPreference(PegDeskConstants.ACCESS_TOKEN) ?: ""
                    }"
                )
                .build()

            chain.proceed(request)
        }

        val httpClient: OkHttpClient.Builder =
            OkHttpClient.Builder().addInterceptor(interceptor)
                .addInterceptor(ConnectivityInterceptor(baseContext))
                .writeTimeout(400,TimeUnit.SECONDS)
                .connectTimeout(400, TimeUnit.SECONDS)
                .readTimeout(400, TimeUnit.SECONDS);

     //   if (!PegDeskEnv.PROD_MODE.equals(baseContext.getString(R.string.environment))) {


            // Create the Interceptor
            val logInterceptor = HttpLoggingInterceptor()
            logInterceptor.level = HttpLoggingInterceptor.Level.BODY
            httpClient.addInterceptor(logInterceptor)
            httpClient.addInterceptor(getChucker(baseContext))

     //   }
        val gsonBuilder = GsonBuilder()
        gsonBuilder.setLenient()
        val gson = gsonBuilder.registerTypeAdapter(
            HistoryResponse::class.java,
            HistoryResponse.HistoryResponseDeserializer()
        ).create()

        versionTwoAccountRetrofit = Retrofit.Builder()
            .baseUrl(baseContext.getString(R.string.base_url_v2))
            .addCallAdapterFactory(CoroutineCallAdapterFactory())
            .addConverterFactory(GsonConverterFactory.create(gson))
            .client(httpClient.build())
            .build()
        return versionTwoAccountRetrofit

    }



    fun getUserRetrofit(): Retrofit {


        if (userRetrofit == null) {
            val interceptor = Interceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json")
                    .header(
                        "authorization",
                        "bearer ${
                            SharedPrefManager.getInstance(baseContext)
                                .getPreference(PegDeskConstants.ACCESS_TOKEN) ?: ""
                        }"
                    )
                    .build()

                chain.proceed(request)
            }

            val refreshInterceptor = Interceptor { chain ->
                val sharedPrefManager = SharedPrefManager.getInstance(baseContext)

                val request = chain.request()

                val response = chain.proceed(request)

                if (response.isSuccessful)
                    return@Interceptor response
                val code = response.code
                if (code == 401) {

                    if (sharedPrefManager.getBooleanPreference(PegDeskConstants.IS_USER_LOGIN)) {


                        val xrefreshToken = PegDeskApp.getRefreshToken(baseContext)!!

                        val myNewResponse =
                            getAuthApi().refreshToken(xrefreshToken).execute()


                        //todo get the token here
                        val token = myNewResponse.body()?.loginData?.user?.access_token
                        val refreshToken = myNewResponse.body()?.loginData?.user?.refresh_token

                        PegLog.d("Token DATA", token.toString())

                        token?.let {
                            sharedPrefManager.setPreference(PegDeskConstants.ACCESS_TOKEN, it)
                            sharedPrefManager.setPreference(
                                PegDeskConstants.REFRESH_TOKEN,
                                refreshToken
                            )
                        }
                        response.body?.close()

                        return@Interceptor chain.proceed(
                            request.newBuilder()
                                .removeHeader("authorization")
                                .addHeader("authorization", "bearer " + token)
                                .build()
                        )
                    } else {
                        return@Interceptor response
                    }

                } else {
                    return@Interceptor response
                }


            }

            val httpClient: OkHttpClient.Builder =
                OkHttpClient.Builder().addInterceptor(interceptor)
                    .addInterceptor(ConnectivityInterceptor(baseContext))
                    .addInterceptor(refreshInterceptor)
                    .connectTimeout(100, TimeUnit.SECONDS)
                    .readTimeout(200, TimeUnit.SECONDS);


        //    if (!PegDeskEnv.PROD_MODE.equals(baseContext.getString(R.string.environment))) {


                val logInterceptor = HttpLoggingInterceptor()
                logInterceptor.level = HttpLoggingInterceptor.Level.BODY
                httpClient.addInterceptor(logInterceptor)
                httpClient.addInterceptor(getChucker(baseContext))
        //    }

            val gson = GsonBuilder()
                .serializeNulls()
                .setLenient()
                .registerTypeAdapter(
                    LoginApiResponse::class.java,
                    LoginApiResponse.LoginApiDeserializer()
                )
                .registerTypeAdapter(
                    TicketItem::class.java,
                    TicketItemDeserializer()
                )
                .registerTypeAdapter(
                    UpdatePaswordDataResponse::class.java,
                    UpdatePaswordDataResponse.UpdatePasswordApiDeserializer()
                )
                .registerTypeAdapter(
                    CHISurveyApiResponse::class.java,
                    CHISurveyApiResponse.CHISurveyApiDeserializer()
                )
                .registerTypeAdapter(
                    VerifyApiResponse::class.java,
                    VerifyApiResponse.VerifyApiDeserializer()
                )
                .registerTypeAdapter(
                    CHICheckApiResponse::class.java,
                    CHICheckApiResponse.CHICheckDeserializer()
                )
                .registerTypeAdapter(
                    PayrollFrontlineUserApiResponse::class.java,
                    PayrollFrontlineUserApiResponse.GetPayrollFrontlineUserDeserializer()
                ).registerTypeAdapter(
                    PayrollFrontlineUserApiResponse::class.java,
                    PayrollFrontlineUserApiResponse.GetPayrollFrontlineUserDeserializer()
                )
                .registerTypeAdapter(
                    QuizeFeedbackApiResponse::class.java,
                    QuizeFeedbackApiResponse.QuizeFeedbackDeserializer()
                )
                .registerTypeAdapter(
                    ShiftUserDetailsApiResponse::class.java,
                    ShiftUserDetailsApiResponse.ShiftUserDeserializer()
                )
                .registerTypeAdapter(
                    CSVExportApiResponse::class.java,
                    CSVExportApiResponse.CSVExportApiDeserializer()
                )
                .registerTypeAdapter(
                    PDFDetailsApiResponse::class.java,
                    PDFDetailsApiResponse.pdfDetailsDeserilaizer()
                )
                .registerTypeAdapter(
                    OwnerUserIdAcccountApiResponse::class.java,
                    OwnerUserIdAcccountApiResponse.OwnerUserApiDeserializer()
                )
                .create()


            userRetrofit = Retrofit.Builder()
                .baseUrl(baseContext.getString(R.string.base_url))
                .addConverterFactory(GsonConverterFactory.create(gson))
//                .addCallAdapterFactory(CoroutineCallAdapterFactory())
                .client(httpClient.build())
                .build()
        }



        return userRetrofit!!
    }


    fun getPayRollRetrofit(): Retrofit {


        if (payrollRetrofit == null) {
            val interceptor = Interceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json")
                    .header(
                        "authorization",
                        "bearer ${
                            SharedPrefManager.getInstance(baseContext)
                                .getPreference(PegDeskConstants.ACCESS_TOKEN) ?: ""
                        }"
                    )
                    .build()

                chain.proceed(request)
            }

            val refreshInterceptor = Interceptor { chain ->
                val sharedPrefManager = SharedPrefManager.getInstance(baseContext)

                val request = chain.request()

                val response = chain.proceed(request)

                if (response.isSuccessful)
                    return@Interceptor response
                val code = response.code
                if (code == 401) {

                    if (sharedPrefManager.getBooleanPreference(PegDeskConstants.IS_USER_LOGIN)) {


                        val xrefreshToken = PegDeskApp.getRefreshToken(baseContext)!!

                        val myNewResponse =
                            getAuthApi().refreshToken(xrefreshToken).execute()


                        //todo get the token here
                        val token = myNewResponse.body()?.loginData?.user?.access_token
                        val refreshToken = myNewResponse.body()?.loginData?.user?.refresh_token

                        PegLog.d("Token DATA", token.toString())

                        token?.let {
                            sharedPrefManager.setPreference(PegDeskConstants.ACCESS_TOKEN, it)
                            sharedPrefManager.setPreference(
                                PegDeskConstants.REFRESH_TOKEN,
                                refreshToken
                            )
                        }
                        response.body?.close()

                        return@Interceptor chain.proceed(
                            request.newBuilder()
                                .removeHeader("authorization")
                                .addHeader("authorization", "bearer " + token)
                                .build()
                        )
                    } else {
                        return@Interceptor response
                    }

                } else {
                    return@Interceptor response
                }


            }

            val httpClient: OkHttpClient.Builder =
                OkHttpClient.Builder().addInterceptor(interceptor)
                    .addInterceptor(ConnectivityInterceptor(baseContext))
                    .addInterceptor(refreshInterceptor)
                    .connectTimeout(100, TimeUnit.SECONDS)
                    .readTimeout(200, TimeUnit.SECONDS);

        //    if (!PegDeskEnv.PROD_MODE.equals(baseContext.getString(R.string.environment))) {

                val logInterceptor = HttpLoggingInterceptor()
                logInterceptor.level = HttpLoggingInterceptor.Level.BODY
                httpClient.addInterceptor(logInterceptor)
                httpClient.addInterceptor(getChucker(baseContext))
        //    }

            val gson = GsonBuilder()
                .serializeNulls()
                .setLenient()
                .registerTypeAdapter(
                    GetSubTaskApiResponse::class.java,
                    GetSubTaskApiResponse.SubTaskDeserializer()
                )
                .registerTypeAdapter(
                    GetAllLeaveApiResponse::class.java,
                    GetAllLeaveApiResponse.AllLeaveDeserializer()
                )
                .registerTypeAdapter(
                    GetLeaveDetailsApiResponse::class.java,
                    GetLeaveDetailsApiResponse.LeaveDetailsDeserializer()
                )
                .registerTypeAdapter(
                    LeaveApprovedApiResponse::class.java,
                    LeaveApprovedApiResponse.LeaveApprovedDeserializer()
                )
                .registerTypeAdapter(
                    NewLeaveApiResponse::class.java,
                    NewLeaveApiResponse.NewLeaveDeserializer()
                )
                .registerTypeAdapter(
                    DeleteLeaveApiResponse::class.java,
                    DeleteLeaveApiResponse.DeleteApiDeserializer()
                )
                .registerTypeAdapter(
                    PayrollFrontlineApiResponse::class.java,
                    PayrollFrontlineApiResponse.PayrollFrontlineDeserializer()
                )
                .registerTypeAdapter(
                    PayrollFrontlineSubTaskApiResponse::class.java,
                    PayrollFrontlineSubTaskApiResponse.PayrollFrontlineSubTaskDeserializer()
                )
                .registerTypeAdapter(
                    UpdateTimeCardApiResponse::class.java,
                    UpdateTimeCardApiResponse.UpdateTimeCardDeserializer()
                )
                .registerTypeAdapter(
                    PayrollSubTaskTicktsApiResponse::class.java,
                    PayrollSubTaskTicktsApiResponse.PayrollSubTaskTicktsApiDeserializer()
                )
                .registerTypeAdapter(
                    GetAvailabilityApiResponse::class.java,
                    GetAvailabilityApiResponse.GetAvailabilityDeserializer()
                )
                .registerTypeAdapter(
                    GetFrontlineUserApiResponse::class.java,
                    GetFrontlineUserApiResponse.GetFrontlineUserDeserializer()
                )
                .registerTypeAdapter(
                    GetAllShiftApiResponse::class.java,
                    GetAllShiftApiResponse.AllShiftDeserializer()
                )
                .registerTypeAdapter(
                    GetShiftListApiResponse::class.java,
                    GetShiftListApiResponse.GetShiftListDeserializer()
                )
                .registerTypeAdapter(
                    GetShiftScheduleDetailsApiResponse::class.java,
                    GetShiftScheduleDetailsApiResponse.GetshiftScheduleDetailsDeserializer()
                )
                .registerTypeAdapter(
                    UpdateShiftScheduleDetailsApiResponse::class.java,
                    UpdateShiftScheduleDetailsApiResponse.updateshiftScheduleDetailsDeserializer()
                )
                .registerTypeAdapter(
                    NotificationApiResponse::class.java,
                    NotificationApiResponse.NotificationDeserializer()
                )
                .registerTypeAdapter(
                    ReadNotificationApiResponse::class.java,
                    ReadNotificationApiResponse.ReadNotificationDeserializer()
                )
                .registerTypeAdapter(
                    CreateShiftApiResponse::class.java,
                    CreateShiftApiResponse.CreateShiftDeserializer()
                )
                .registerTypeAdapter(
                    UpdateShiftApiResponse::class.java,
                    UpdateShiftApiResponse.UpdateShiftDeserializer()
                )
                .registerTypeAdapter(
                    ShiftCheckApiResponse::class.java,
                    ShiftCheckApiResponse.shiftCheckApiDeserializer()
                )
                .registerTypeAdapter(
                    EditShiftApiResponse::class.java,
                    EditShiftApiResponse.EditShiftDeserializer()
                )
                .registerTypeAdapter(
                    GetAllSwapListApiResponse::class.java,
                    GetAllSwapListApiResponse.AllSwapDeserializer()
                )
                .registerTypeAdapter(
                    GetOneSwapRequestApiResponse::class.java,
                    GetOneSwapRequestApiResponse.GetOneSwapRequestDeserializer()
                )
                .registerTypeAdapter(
                    GetUserListsApiResponse::class.java,
                    GetUserListsApiResponse.userListDeserializer()
                )
                .registerTypeAdapter(
                    GetJobsListsApiResponse::class.java,
                    GetJobsListsApiResponse.JobListDeserializer()
                )
                .registerTypeAdapter(
                    ShiftApprovedApiResponse::class.java,
                    ShiftApprovedApiResponse.ShiftApprovedDeserializer()
                )
                .registerTypeAdapter(
                    DeleteShiftApiResponse::class.java,
                    DeleteShiftApiResponse.DeleteShiftApiDeserializer()
                )
                .registerTypeAdapter(
                    GetOverrideAvailabilityRequestApiResponse::class.java,
                    GetOverrideAvailabilityRequestApiResponse.OverrideAvailabilityRequestDeserializer()
                )
                .registerTypeAdapter(
                    OverrideApprovedApiResponse::class.java,
                    OverrideApprovedApiResponse.OverrideApprovedAvailabilityDeserializer()
                )
                .registerTypeAdapter(
                    GetAvailablityApiResponse::class.java,
                    GetAvailablityApiResponse.AvailablityDeserializer()
                ) .registerTypeAdapter(
                    GetCompanyListsApiResponse::class.java,
                    GetCompanyListsApiResponse.JobListDeserializer()
                ) .registerTypeAdapter(
                    GetCleaningWorkerListResponse::class.java,
                    GetCleaningWorkerListResponse.JobListDeserializer()
                )
                .registerTypeAdapter(
                    UserApiResponse::class.java,
                    UserApiResponse.AllUserDeserializer()
                )
                .registerTypeAdapter(
                    GetShiftListBasedOnIDApiResponse::class.java,
                    GetShiftListBasedOnIDApiResponse.getShiftListIdDeserializer()
                )
                .registerTypeAdapter(
                    GetSwapAvailablityApiResponse::class.java,
                    GetSwapAvailablityApiResponse.getSwapAvailablityDeserializer()
                )
                .registerTypeAdapter(
                    GetShiftAndTimeApiResponse::class.java,
                    GetShiftAndTimeApiResponse.GetShiftAndTimeDeserializer()
                )
                .registerTypeAdapter(
                    TeamChecklistApiResponse::class.java,
                    TeamChecklistApiResponse.GetTeamChecklistDeserializer()
                )
                .registerTypeAdapter(
                    GetAvailablitySlotsApiResponse::class.java,
                    GetAvailablitySlotsApiResponse.GetAvailablitySlotsDeserializer()
                )
                .registerTypeAdapter(
                    FrontlineMyshiftsApiResponse::class.java,
                    FrontlineMyshiftsApiResponse.MyShiftRequestDeserializer()
                )
                .registerTypeAdapter(
                    FaceRecognizeApiResponse::class.java,
                    FaceRecognizeApiResponse.FaceCheckDeserializer()
                )
                .registerTypeAdapter(
                    FacetimeApiResponse::class.java,
                    FacetimeApiResponse.FacetimeApiDeserializer()
                )
                .registerTypeAdapter(
                    TimecardCorrectionRequestApiResponse::class.java,
                    TimecardCorrectionRequestApiResponse.GetTimeCardCorrectionsDeserializer()
                )
                .registerTypeAdapter(
                    TimecardCorrectionDetailsApiResponse::class.java,
                    TimecardCorrectionDetailsApiResponse.GetTimeCardCorrectionsDeserializer()
                )
                .registerTypeAdapter(
                    ClockinApiResponse::class.java,
                    ClockinApiResponse.ClockINDeserializer()
                )
                .registerTypeAdapter(
                    ClockOutApiResponse::class.java,
                    ClockOutApiResponse.ClockOutDeserializer()
                )
                .registerTypeAdapter(
                    MealBreakApiResponse::class.java,
                    MealBreakApiResponse.mealBreakDeserializer()
                )
                .registerTypeAdapter(
                    MealPenaltyApiResponse::class.java,
                    MealPenaltyApiResponse.MealPenaltyDeserializer()
                )
                .registerTypeAdapter(
                    GetCurrentTicketsApiResponse::class.java,
                    GetCurrentTicketsApiResponse.GetCurrentTicketsDeserializer()
                )
                .registerTypeAdapter(
                    GetCurrentTicketsNewApiResponse::class.java,
                    GetCurrentTicketsNewApiResponse.GetCurrentTicketsNewDeserializer()
                )
                .registerTypeAdapter(
                    TimesheetListsApiResponse::class.java,
                    TimesheetListsApiResponse.GetTimesheetsDeserializer()
                )
                .registerTypeAdapter(
                    RateListsApiResponse::class.java,
                    RateListsApiResponse.RateListsDeserializer()
                ).registerTypeAdapter(
                    FaceCheckApiResponse::class.java,
                    FaceCheckApiResponse.FaceCheckDeserializer()
                )
                .create()


            payrollRetrofit = Retrofit.Builder()
                .baseUrl(baseContext.getString(R.string.payroll_base_url))
                .addConverterFactory(GsonConverterFactory.create(gson))
//                .addCallAdapterFactory(CoroutineCallAdapterFactory())
                .client(httpClient.build())
                .build()
        }



        return payrollRetrofit!!
    }

    fun getPresign(): Retrofit {


        if (preSign == null) {
            val interceptor = Interceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json")
//                    .header(
//                        "authorization",
//                        "bearer ${
//                            SharedPrefManager.getInstance(baseContext)
//                                .getPreference(PegDeskConstants.ACCESS_TOKEN) ?: ""
//                        }"
//                    )
                    .build()

                chain.proceed(request)
            }

            val refreshInterceptor = Interceptor { chain ->
                val sharedPrefManager = SharedPrefManager.getInstance(baseContext)

                val request = chain.request()

                val response = chain.proceed(request)

                if (response.isSuccessful)
                    return@Interceptor response
                val code = response.code
                if (code == 401) {

                    if (sharedPrefManager.getBooleanPreference(PegDeskConstants.IS_USER_LOGIN)) {


                        val xrefreshToken = PegDeskApp.getRefreshToken(baseContext)!!

                        val myNewResponse =
                            getAuthApi().refreshToken(xrefreshToken).execute()


                        //todo get the token here
                        val token = myNewResponse.body()?.loginData?.user?.access_token
                        val refreshToken = myNewResponse.body()?.loginData?.user?.refresh_token

                        PegLog.d("Token DATA", token.toString())

                        token?.let {
                            sharedPrefManager.setPreference(PegDeskConstants.ACCESS_TOKEN, it)
                            sharedPrefManager.setPreference(
                                PegDeskConstants.REFRESH_TOKEN,
                                refreshToken
                            )
                        }
                        response.body?.close()

                        return@Interceptor chain.proceed(
                            request.newBuilder()
                                .removeHeader("authorization")
                                //.addHeader("authorization", "bearer " + token)
                                .build()
                        )
                    } else {
                        return@Interceptor response
                    }

                } else {
                    return@Interceptor response
                }


            }

            val httpClient: OkHttpClient.Builder =
                OkHttpClient.Builder().addInterceptor(interceptor)
                    .addInterceptor(ConnectivityInterceptor(baseContext))
                    .addInterceptor(refreshInterceptor)
                    .connectTimeout(100, TimeUnit.SECONDS)
                    .readTimeout(200, TimeUnit.SECONDS);

         //   if (!PegDeskEnv.PROD_MODE.equals(baseContext.getString(R.string.environment))) {

                val logInterceptor = HttpLoggingInterceptor()
                logInterceptor.level = HttpLoggingInterceptor.Level.BODY
                httpClient.addInterceptor(logInterceptor)
                httpClient.addInterceptor(getChucker(baseContext))
         //   }

            val gson = GsonBuilder()
                .serializeNulls()
                .setLenient()
                .registerTypeAdapter(
                    PresignedApiResponse::class.java,
                    PresignedApiResponse.PresignedApiDeserializer()
                )
                .create()


            preSign = Retrofit.Builder()
                .baseUrl(baseContext.getString(R.string.payroll_base_url))
                .addConverterFactory(GsonConverterFactory.create(gson))
//                .addCallAdapterFactory(CoroutineCallAdapterFactory())
                .client(httpClient.build())
                .build()
        }



        return preSign!!
    }

    fun getAuthApi(): AuthApi {
        return defaultRetrofit.create(AuthApi::class.java)
    }

    fun getUserApi(): UserApi {
        return getUserRetrofit().create(UserApi::class.java)
    }

    fun getPayrollFrontlineUserApi(): PayrollFrontlineUserApi {
        return getUserRetrofit().create(PayrollFrontlineUserApi::class.java)
    }

    fun getConfigApi(): ConfigApi {
        return getUserRetrofit().create(ConfigApi::class.java)
    }


    fun getInspectionApi(): InspectionApi {
        return getUserRetrofit().create(InspectionApi::class.java)
    }

    fun getTicketsApi(): TicketsApi {
        return getUserRetrofit().create(TicketsApi::class.java)
    }

    fun getLogBookApi():LogbookApi{
        return getUserRetrofit().create(LogbookApi::class.java)


    }

    fun getTaskApi(): TaskApi {
        return getPayRollRetrofit().create(TaskApi::class.java)
    }

    fun getLeaveApi(): LeaveApi {
        return getPayRollRetrofit().create(LeaveApi::class.java)
    }

    fun getAvailabilityApi(): AvailabilityApi {
        return getPayRollRetrofit().create(AvailabilityApi::class.java)
    }

    fun ShiftApi(): ShiftApi {
        return getPayRollRetrofit().create(ShiftApi::class.java)
    }

    fun OverrideApi(): OverrideAvailabilityApi {
        return getPayRollRetrofit().create(OverrideAvailabilityApi::class.java)
    }

    fun notificationApi(): NotificationApi? {
        return getPayRollRetrofit().create(NotificationApi::class.java)
    }

    fun getPayrollFrontlineApi(): PayrollFrontlineApi {
        return getPayRollRetrofit().create(PayrollFrontlineApi::class.java)
    }

    fun PresignApi(): PresignImageApi {
        return getPresign().create(PresignImageApi::class.java)
    }

    fun getCreateShiftApi(): CreateShiftApi {
        return getPayRollRetrofit().create(CreateShiftApi::class.java)
    }

    fun getAccountsApi(): AccountsApi {
        return getUserRetrofit().create(AccountsApi::class.java)
    }

    fun getVersionTwoAccountApi():AccountsApi{
        return getVersionTwoAccountRetrofit().create(AccountsApi::class.java)
    }

    fun getScheduleApi(): AccountsApi {
        return getFrontLineRetrofit().create(AccountsApi::class.java)

    }

    fun getScheduleStatusApi(): FrontLineApi {
        return getFrontLineRetrofit().create(FrontLineApi::class.java)

    }

    fun scanQR(): DefaultApi {
        return getFrontLineRetrofit().create(DefaultApi::class.java)
    }

    fun getDefaultApi(): DefaultApi {
        return defaultRetrofit.create(DefaultApi::class.java)
    }

    fun updatePassword(): AuthApi {
        return getUserRetrofit().create(AuthApi::class.java)
    }

    fun getAttachmentsApi(): AttachmentApi {
        return getUserRetrofit().create(AttachmentApi::class.java)
    }

    fun getQuotesApi(): QuotesApi {
        return getUserRetrofit().create(QuotesApi::class.java)
    }
   fun getLogbookApi(): LogbookApi {
        return getUserRetrofit().create(LogbookApi::class.java)
    }
    fun getScheduleUserApi(): ScheduleApi {
        return getUserRetrofit().create(ScheduleApi::class.java)
    }
    fun getTeamManagementApi(): TeamManagementApi {
        return getPayRollRetrofit().create(TeamManagementApi::class.java)
    }

    fun getChartManagementApi(): TeamManagementApi {
        return getUserRetrofit().create(TeamManagementApi::class.java)
    }
    fun getInventoryModuleApi(): InventoryModuleApi {
        return getUserRetrofit().create(InventoryModuleApi::class.java)
    }
    fun FaceApi(): PayrollFaceRecognizationApi {
        return getPayRollRetrofit().create(PayrollFaceRecognizationApi::class.java)
    }
    fun getSafetyApi(): SafetyApi {
        return getUserRetrofit().create(SafetyApi::class.java)
    }
    fun getSafetyApiPayroll(): SafetyApi {
        return getPayRollRetrofit().create(SafetyApi::class.java)
    }

    fun clearAll() {
        INSTANCE = null
        userRetrofit == null
    }

    fun logout() {
        userRetrofit = null
    }


}


