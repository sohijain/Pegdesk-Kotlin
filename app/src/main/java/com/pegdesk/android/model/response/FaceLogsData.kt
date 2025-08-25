package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.retrofit.inner.PhotoUrls

data class FaceLogsData(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("entity_type")
    var entity_type: String? = null,
    @SerializedName("entity_id")
    var entity_id: String? = null,
    @SerializedName("user_id")
    var user_id: String? = null,
    @SerializedName("attempt")
    var attempt: String? = null,
    @SerializedName("photo_path")
    var photo_path: String? = null,
    @SerializedName("status")
    var status: String? = null,
    @SerializedName("comments")
    var comments: String? = null,
    @SerializedName("shift_action")
    var shift_action: String? = null,
    @SerializedName("photo_urls")
    var photo_urls: PhotoUrls
)