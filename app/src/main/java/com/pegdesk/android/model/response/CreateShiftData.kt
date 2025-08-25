package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class CreateShiftData (
    @SerializedName("id")
    var id : Int?=null,
    @SerializedName("start_date")
    var start_date : String?=null,
    @SerializedName("end_date")
    var end_date : String?=null,
    @SerializedName("start_time")
    var start_time : String?=null,
    @SerializedName("end_time")
    var end_time : String?=null,
    @SerializedName("notes")
    var notes : String?=null,
    @SerializedName("status")
    var status : String?=null,
    @SerializedName("user_id")
    var user_id : String?=null,
    @SerializedName("created_by")
    var created_by : String?=null,
    @SerializedName("active_status")
    var active_status : String?=null,
    @SerializedName("created_at")
    var created_at : String?=null,
    @SerializedName("updated_at")
    var updated_at : String?=null,
    @SerializedName("accounts")
    var accounts : ArrayList<Accounts>?=null,
    @SerializedName("createdBy")
    var createdBy : CreatedByData,
    @SerializedName("assignedTo")
    var assignedTo : AssignedToData
)