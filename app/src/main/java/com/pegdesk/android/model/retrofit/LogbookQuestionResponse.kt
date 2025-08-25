package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.LogbookQuestionData

data class LogbookQuestionResponse (

    @SerializedName("question" ) var question : ArrayList<LogbookQuestionData> = arrayListOf()

): BaseResponse()