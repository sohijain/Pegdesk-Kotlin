package com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.Area
import com.pegdesk.android.model.retrofit.inner.FrontlineTasksItem
import com.pegdesk.android.model.retrofit.inner.LastSync

data class QrScanResponse (

	@field:SerializedName("area")
	val area: Area? = null,

	@field:SerializedName("last_sync")
	val lastSync: LastSync? = null,

	@field:SerializedName("frontline_tasks")
	val frontlineTasks: List<FrontlineTasksItem?>? = null
):BaseResponse()