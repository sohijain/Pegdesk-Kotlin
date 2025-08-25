package com.pegdesk.android.managers.retrofit

import com.pegdesk.android.model.response.CreateTaskModel
import com.pegdesk.android.model.retrofit.QrScanResponse
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface DefaultApi {
   /* @Multipart
    @PUT
    suspend fun uploadAsset(
        @Url uploadUrl: String,
        @Header("Content-Type") contentType:String,
        @Part file: MultipartBody.Part
    ): Response<ResponseBody>*/

    @PUT
    suspend fun uploadFile(
        @Url uploadUrl: String,
        @Body body:RequestBody
    ): Response<ResponseBody>

    @GET("areas/{area_id}")
    suspend fun qrScanResponse(@Path("area_id") areaId: String?):Response<QrScanResponse>

    @PUT("areas/{id}/create_task")
    suspend fun createTask(@Path("id")id:String?): Response<CreateTaskModel>

}