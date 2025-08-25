package com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.PresignedUrlsItem

data class PresignUrlsResponse(

	@field:SerializedName("presigned_urls")
	val presignedUrls: List<PresignedUrlsItem>? = null
):BaseResponse()