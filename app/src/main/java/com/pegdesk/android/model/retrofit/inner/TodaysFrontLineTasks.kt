package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.retrofit.inner.FrontlineTasksItem

data class TodaysFrontLineTasks(

	@field:SerializedName("frontline_tasks")
	val frontlineTasks: List<FrontlineTasksItem>? = null
)