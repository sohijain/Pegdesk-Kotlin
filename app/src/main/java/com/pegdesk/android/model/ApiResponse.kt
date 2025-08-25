package com.pegdesk.android.model

import com.pegdesk.android.enums.ApiStatus


class ApiResponse<T> (
    var status: ApiStatus, var data: T?,
    var message: String?
)  {

    companion object{
        fun <T> success(data: T): ApiResponse<T> {
            return ApiResponse(ApiStatus.SUCCESS, data, null)
        }

        fun <T> error(msg: String, data: T? = null): ApiResponse<T> {
            return ApiResponse(ApiStatus.ERROR, data, msg)
        }

        fun <T> loading(): ApiResponse<T> {
            return ApiResponse(ApiStatus.LOADING, null, null)
        }

    }


}