package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse

class CleaningWorkerResponse(
    @SerializedName("data") var data: ArrayList<CleaningWorkerListData> = arrayListOf()
) : BaseResponse()

data class CleaningWorkerListData(
    var id: String = "",
    var role: String = "",
    var email: String = "",
    var first_name: String = "",
    var last_name: String = "",
    var active_status: String = "",
    var created_at: String = "",
    var updated_at: String = "",
)