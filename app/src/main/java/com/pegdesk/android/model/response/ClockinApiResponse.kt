package com.app.immortal.models

import com.google.gson.*
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AccountDatas
import com.pegdesk.android.repository.com.pegdesk.android.model.response.RateData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BaseApiResponse
import java.lang.reflect.Type

class ClockinApiResponse : BaseApiResponse() {
    var clockInData: ClockInDatas? = null

    class ClockINDeserializer : JsonDeserializer<ClockinApiResponse> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): ClockinApiResponse? {
            val clockINApi = ClockinApiResponse()
            val jsonObject = json?.asJsonObject

            if (jsonObject != null) {
                if (jsonObject.has("success")) {
                    clockINApi.success = jsonObject.get("success").asBoolean

                    if (clockINApi.success == true) {
                        clockINApi.clockInData = Gson().fromJson(jsonObject, ClockInDatas::class.java)
                    }
                    if (jsonObject.has("code")) {
                        clockINApi.code = jsonObject.get("code").asString
                    }
                    if (jsonObject.has("message")) {
                        clockINApi.message = jsonObject.get("message").asString
                    }
                } else {
                    if (jsonObject.has("code")) {
                        clockINApi.code = jsonObject.get("code").asString
                    }
                    if (jsonObject.has("message")) {
                        clockINApi.message = jsonObject.get("message").asString
                    }
                }
            }
            return clockINApi
        }
    }
}

data class ClockInDatas(
    val id: Int,
    val date: String,
    val day: String,
    val check_int_at: String?,
    val check_out_at: String?,
    val total_break_minutes: String?,
    val total_rest_minutes: String?,
    val total_penalty_minutes: String?,
    val working_minutes: String?,
    val overtime: String?,
    val total_time: String?,
    val status: String,
    val is_swap: String?,
    val penalty: String?,
    val waived: String?,
    val user_id: String,
    val shift_id: String,
    val active_status: String,
    val created_at: String,
    val updated_at: String,
    val is_meal_break: String,
    val penalty_reason: String?,
    val feedback: String?,
    val shift: Shift,
    val breaks: ArrayList<Break>,
    val shiftDetailJobs: ArrayList<shiftDetailJobs>,
    val accounts: ArrayList<AccountDatas>
)

data class Shift(
    val id: Int,
    val start_date: String,
    val end_date: String,
    val start_time: String,
    val end_time: String,
    val user_id: String,
    val notes: String
)

data class Break(
    val id: Int,
    val type: String,
    val start: String?,
    val end: String?,
    val total_minutes: String?,
    val shift_detail_id: String,
    val active_status: String,
    val created_at: String?,
    val updated_at: String,
    val expected_start: String,
    val expected_end: String,
    val penalty: String?,
    val reason: String?,
    val missed: String?,
    val waived: String?
)

data class shiftDetailJobs(
    val id: String,
    val shift_id: String,
    val shift_detail_id: String?,
    val account_id: String?,
    val start_at: String?,
    val end_at: String,
    val status: String,
    val total_minutes: String?,
    val customer_pay: String?,
    val account: AccountDatas,
    val rate: RateData
)