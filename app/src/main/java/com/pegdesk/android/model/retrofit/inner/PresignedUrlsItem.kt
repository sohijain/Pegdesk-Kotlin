package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.PhotoPathsUrls

data class PresignedUrlsItem(

	@field:SerializedName("attachment_path")
	val attachmentPath: String? = null,

	@field:SerializedName("presigned_url")
	val presignedUrl: String? = null,

	@field:SerializedName("full_attachment_url")
	val fullAttachmentUrl: String? = null,

//	@field:SerializedName("photo_urls")
//	var photo_urls : PhotoPathsUrls,

	@field:SerializedName("photo_urls")
	var photo_urls : PhotoUrls,
)