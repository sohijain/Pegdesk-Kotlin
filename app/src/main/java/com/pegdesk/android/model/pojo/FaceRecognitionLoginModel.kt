package com.pegdesk.android.model.pojo

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse

data class FaceRecognitionLoginModel(

    @SerializedName("user"    ) var user    : FaceRecognitionUser?    = FaceRecognitionUser()
):BaseResponse()

data class FaceRecognitionUser(

    @SerializedName("user"          ) var user         : User?   = User(),
    @SerializedName("token"         ) var token        : String? = null,
    @SerializedName("refresh_token" ) var refreshToken : String? = null
):BaseResponse()

