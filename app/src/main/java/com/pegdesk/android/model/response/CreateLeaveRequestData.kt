package com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.convertDateToUTCServerFormat
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.toRequestJson
import com.pegdesk.android.removeNulls
import com.pegdesk.android.repository.com.pegdesk.android.model.response.LeaveAttachments
import com.pegdesk.android.utils.JsonUtils
import org.json.JSONObject

data class CreateLeaveRequestData(
    @SerializedName("id"            ) var id           : Int?                   = null,
    @SerializedName("type"          ) var type         : String?           = null,
    @SerializedName("day_coverage"  ) var dayCoverage  : String?           = null,
    @SerializedName("start_date"    ) var startDate    : String?           = null,
    @SerializedName("end_date"      ) var endDate      : String?           = null,
    @SerializedName("time_duration" ) var timeDuration : String?           = null,
    @SerializedName("manager_id"    ) var managerId    : String?              = null,
    @SerializedName("department_id" ) var departmentId : String?              = null,
    @SerializedName("attachments"   ) var attachments  : ArrayList<String> = arrayListOf(),
    @SerializedName("start_time") var startTime:String ?=null,
    @SerializedName("end_time") var endTime:String ?=null,
    @SerializedName("info") var info :String ?=null,
    @SerializedName("account_id") var accountId :String?=null

)


{
    fun toLeaveRequestJson(attachmentAdded:Boolean): JSONObject {
        val string = JsonUtils.toJson(this)
        val jsonObject = JSONObject(string)

        if (jsonObject.has("day_coverage")){
            if (jsonObject.get("day_coverage").equals("full")){
                jsonObject.remove("time_duration")
            }
        }
        if (!attachmentAdded) {

            jsonObject.remove("attachments")
        }

        val returnObject = jsonObject.removeNulls()
        return returnObject
    }

}

