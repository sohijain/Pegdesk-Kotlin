package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse

class EditTicketAssignToApiResponse (
    @SerializedName("users") var data: ArrayList<EditTicketAssignToData> = arrayListOf()
) : BaseResponse()

data class EditTicketAssignToData(

    @SerializedName("id") var id: String,
    @SerializedName("mode") var mode: String? = null,
    @SerializedName("first_name") var first_name: String? = null,
    @SerializedName("last_name") var last_name: String? = null,
    @SerializedName("email") var email: String? = null,
    @SerializedName("active_status") var active_status: Int? = null,
    val inventory_access: List<String>?


)