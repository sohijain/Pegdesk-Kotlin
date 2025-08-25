package com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit

import com.app.immortal.models.NotificationApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ReadNotificationApiResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Query

interface NotificationApi {

    @GET("notification/list")
    suspend fun getList() : Response<NotificationApiResponse>

    @PUT("notification/read")
    suspend fun readNotification() : Response<ReadNotificationApiResponse>

    @PUT("notification/read")
    suspend fun readNotificatonId(@Query("notification_id")notification_id:Int) : Response<ReadNotificationApiResponse>

}