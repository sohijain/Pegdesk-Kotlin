package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.model.retrofit.inner.PhotoUrls

data class InventoryTicketAttachmentPhotoPath(
    @field:SerializedName("photo_path")
    var photoPath: String? = null,

    @field:SerializedName("id")
    val id: String = PegDeskApp.getLocalID(),

    @field:SerializedName("photo_urls")
    val photoUrls: PhotoUrls? = null,
)
