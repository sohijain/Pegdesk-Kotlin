package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName

class DeepCleanTicketPreviewData(
    @SerializedName("success") var success: Boolean,
    @SerializedName("id") var id: Int,
    @SerializedName("subject") var subject: String,
    @SerializedName("message") var message: String,
)