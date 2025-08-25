package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.User

data class StatusLog(
    @SerializedName("status"      ) var status     : String? = null,
    @SerializedName("updated_at"  ) var updatedAt  : String? = null,
    @SerializedName("entity_id"   ) var entityId   : String? = null,
    @SerializedName("entity_type" ) var entityType : String? = null,
    @SerializedName("user_id"     ) var userId     : String? = null,
    @SerializedName("user"        ) var user       : User?=null
)
