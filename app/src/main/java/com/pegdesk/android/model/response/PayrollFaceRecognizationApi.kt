package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.JsonObject
import com.pegdesk.android.model.pojo.FaceRecognitionLoginModel
import com.pegdesk.android.model.response.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface PayrollFaceRecognizationApi {
    @POST("config/face/recognize")
    suspend fun faceCheck(@Body gsonObject: JsonObject): Response<FaceRecognitionLoginModel>

    @POST("shift/checkIn")
    suspend fun faceClockIn(@Header("Authorization") token: String, @Body gsonObject: JsonObject): Response<FaceClockinApiResponse>
}