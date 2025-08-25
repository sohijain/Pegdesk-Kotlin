package com.pegdesk.android.managers.retrofit

import com.pegdesk.android.model.BaseResponse
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.Query

interface AttachmentApi {

    @DELETE("attachments")
    suspend fun deleteAttachments(@Query("attachment_ids") ids: String): Response<BaseResponse>
}