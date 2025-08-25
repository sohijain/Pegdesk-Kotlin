package com.pegdesk.android.model.response

import com.pegdesk.android.model.retrofit.inner.Photopath
import com.pegdesk.android.removeNulls
import com.pegdesk.android.repository.com.pegdesk.android.model.response.InventoryPhotoPath
import com.pegdesk.android.utils.JsonUtils
import org.json.JSONObject

data class TicketXX(
    var attachments: List<InventoryPhotoPath>? = null,
    var delivery: Delivery?=null,
    var is_extras: Boolean?=null,
    var status: String?=null
) {
    fun toRequestAssociateInventoryJson(): JSONObject {

        val string = JsonUtils.toJson(this)
        val jsonObject = JSONObject(string)
        jsonObject.remove("ticket_created_for_inspection")
        jsonObject.remove("account")
        jsonObject.remove("category")
        jsonObject.remove("requestor_user")
        jsonObject.remove("user")
        jsonObject.remove("updated_at")
        jsonObject.remove("created_at")
        jsonObject.remove("categoryItem")
        jsonObject.remove("is_sync")
        jsonObject.remove("readableDueTime")
        jsonObject.remove("readableCreateTime")
        jsonObject.remove("readableUpdateTime")
        jsonObject.remove("chi_ticket")
        jsonObject.remove("isDeficient")
        jsonObject.remove("chi_survey_response_id")
        jsonObject.remove("timezone_config_id")
        jsonObject.remove("raised_by_id")
        jsonObject.remove("comments_attributes")
        jsonObject.remove("platform")
        jsonObject.remove("start_time")
        jsonObject.remove("updated_by")
        jsonObject.remove("updated_on")
        jsonObject.remove("app_updated_on")
        jsonObject.remove("status_log")
        jsonObject.remove("is_emergency")
        jsonObject.remove("manager_id")
        jsonObject.remove("approver_id")
        jsonObject.remove("supervisor_id")
        jsonObject.remove("delivery_at")
        jsonObject.remove("creator_id")
        jsonObject.remove("creator")
        jsonObject.remove("manager")
        jsonObject.remove("approver")
        jsonObject.remove("supervisor")
        jsonObject.remove("status_log")
        jsonObject.remove("updated_on")
        jsonObject.remove("updated_by")
        jsonObject.remove("accepted_at")
        jsonObject.remove("accepted_by")
        jsonObject.remove("account_id")
        jsonObject.remove("active_status")
        jsonObject.remove("attachments_attributes")
        jsonObject.remove("cancelled_by")
        jsonObject.remove("category_id")
        jsonObject.remove("due_on")
        jsonObject.remove("elapsed_days")
        jsonObject.remove("emails_sent_to_count")
        jsonObject.remove("end_time")
        jsonObject.remove("fulfillmentManager")
        jsonObject.remove("history")
        jsonObject.remove("id")
        jsonObject.remove("inspection_id")
        jsonObject.remove("items")
        jsonObject.remove("private")
        jsonObject.remove("line_item_id")
        jsonObject.remove("location")
        jsonObject.remove("location_id")
        jsonObject.remove("message")
        jsonObject.remove("mode")
        jsonObject.remove("pegassure_feedback_id")
        jsonObject.remove("priority")
        jsonObject.remove("priority_ticket")
        jsonObject.remove("private_ticket")
        jsonObject.remove("region_id")
        jsonObject.remove("resolved_user")
        jsonObject.remove("section_id")
        jsonObject.remove("subject")
        jsonObject.remove("ticket_event_id")
        jsonObject.remove("user_id")
        jsonObject.remove("pegassure_feedback")
        jsonObject.remove("newItems")

        if (jsonObject.has("attachments")) {
            jsonObject.remove("id")
            jsonObject.remove("photo_urls")
        }
        val returnObject = jsonObject.removeNulls()
        return returnObject

    }
}
