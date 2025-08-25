package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.AccountsInfoItem
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CleaningWorkerData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.JobsData

data class GetAllCleaningWorker(

	@field:SerializedName("data")
		val cleaningWorker: ArrayList<UserListData>? = null
):BaseResponse()

