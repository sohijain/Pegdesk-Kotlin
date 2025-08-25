package com.example.example

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse


data class LogbookResponse (

  @SerializedName("count"       ) var count       : String?                = null,
  @SerializedName("pages"       ) var pages       : Int?                   = null,
  @SerializedName("logbookLogs" ) var logbookLogs : ArrayList<LogbookLogs> = arrayListOf()

): BaseResponse()