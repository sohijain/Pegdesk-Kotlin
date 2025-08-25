package com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit

import com.google.gson.JsonObject
import com.pegdesk.android.repository.com.pegdesk.android.model.response.PresignedApiResponse
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.PATCH
import retrofit2.http.PUT
import retrofit2.http.Url


interface PresignImageApi {

    @PATCH("config/public/presignUrl?id=100&name=face")
    suspend fun presignedurl(@Body gsonObject: JsonObject) : Response<PresignedApiResponse>

    @PUT
    suspend fun updateImage(@Url url: String?, @Body image : RequestBody?) : Response<ResponseBody?>

}