package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanChartTicketsData
import com.pegdesk.android.utils.JsonUtils

class ScheduleOccurrenceTicketApiResponse (
    @SerializedName("occurrence" ) var occurrence : ArrayList<String> = arrayListOf()
): BaseResponse()
