package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.PhotoUrls

data class LeaveAttachments(
    @SerializedName("id"            ) var id           : String?    = null,
    @SerializedName("category"      ) var category     : Int?       = null,
    @SerializedName("entity_type"   ) var entityType   : String?    = null,
    @SerializedName("entity_id"     ) var entityId     : String?    = null,
    @SerializedName("photo_path"    ) var photoPath    : String?    = null,
    @SerializedName("active_status" ) var activeStatus : String?    = null,
    @SerializedName("created_at"    ) var createdAt    : String?    = null,
    @SerializedName("updated_at"    ) var updatedAt    : String?    = null,
    @SerializedName("photo_urls"    ) var photoUrls    : PhotoUrls? = PhotoUrls()
)
