package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.pojo.ShiftDetailJob

data class RateListsData(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("type_id")
    var type_id: String? = null,
    @SerializedName("description")
    var description: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null,
    @SerializedName("account_rate_id")
    var account_rate_id: String? = null,
    @SerializedName("account_id")
    var account_id: String? = null

)