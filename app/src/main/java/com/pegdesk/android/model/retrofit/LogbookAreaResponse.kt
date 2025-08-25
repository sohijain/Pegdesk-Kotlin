package com.example.example

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse


data class LogbookAreaResponse (

  @SerializedName("logbooks" ) var logbooks : ArrayList<Logbooks> = arrayListOf()

):BaseResponse()