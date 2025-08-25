package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.bitcot.temocare.client.models.gson.CreatedBy
import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.PhotoUrls

data class AvailablityData(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("start_date")
    var start_date: String? = null,
    @SerializedName("end_date")
    var end_date: String? = null,
    @SerializedName("user_id")
    var user_id: String? = null,
    @SerializedName("created_by")
    var created_by: String? = null,
    @SerializedName("updated_at")
    var updated_at: String? = null,
    @SerializedName("user")
    var user: UserData,
    @SerializedName("created")
    var created: CreatedBy,

)