package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class InventoryPhotoPath(
    @field:SerializedName("photo_path")
    var photoPath: String? = null,
)
