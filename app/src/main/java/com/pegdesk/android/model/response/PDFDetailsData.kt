package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.example.example.LogbookLogs
import com.example.example.PlaybookItem
import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.LogBookDetailResponse
import com.pegdesk.android.model.response.ScanModel
import com.pegdesk.android.model.retrofit.CreateLogBookRespnse

data class PDFDetailsData (
    @SerializedName("id")
    var id : Int?=null,
    @SerializedName("name")
    var name : String?=null,
    @SerializedName("qr_code")
    var qr_code : String?=null,
    @SerializedName("log_number")
    var log_number : String?=null,
    @SerializedName("days")
    var days : List<Int>?=null,
    @SerializedName("schedule_at")
    var schedule_at : String?=null,
    @SerializedName("turn off")
    var turn_off : String?=null,
    @SerializedName("account_id")
    var account_id : String?=null,
    @SerializedName("floor_id")
    var floor_id : String?=null,
    @SerializedName("area_type_id")
    var area_type_id : String?=null,
    @SerializedName("active_status")
    var active_status : String?=null,
    @SerializedName("created_at")
    var created_at : String?=null,
    @SerializedName("updated_at")
    var updated_at : String?=null,
    @SerializedName("critical")
    var critical : String?=null,
    @SerializedName("area_type")
    var area_type : ScanModel.Area.AreaType?=null,
    @SerializedName("account")
    var account : AccountDatas?=null,
    @SerializedName("floor")
    var floor : ScanModel.LastSync.Area.Floor?=null,
    @SerializedName("logbook_time_slot")
    var logbook_time_slot : ArrayList<CreateLogBookRespnse.LogbookLog.LogbookTimeSlots>,
    @SerializedName("logbook_logs")
    var logbook_logs : ArrayList<LogbookLogs>,
    @SerializedName("playbook")
    var playbook : ArrayList<PlaybookItem>,
    @SerializedName("qr_code_urls")
    var qr_code_urls : LogBookDetailResponse.LogbookLog.Logbook.QrCodeUrls
)