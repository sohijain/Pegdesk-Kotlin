package com.pegdesk.android.model.retrofit.inner

import android.location.Location
import com.google.gson.annotations.SerializedName
import com.pegdesk.android.*
import com.pegdesk.android.database.entities.TicketEntity
import com.pegdesk.android.database.entities.combined.TicketWithAllAttributes
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.response.*
import com.pegdesk.android.model.response.PegassureFeedback
import com.pegdesk.android.model.retrofit.Delivery
import com.pegdesk.android.repository.com.pegdesk.android.model.response.*
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CancelledBy
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreatedBy
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.PCTLogs
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.ResolvedUser
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import org.json.JSONObject
import java.util.*
import kotlin.collections.ArrayList

data class TicketItem(

    @field:SerializedName("id")
    val id: String = PegDeskApp.getLocalID(),

    @field:SerializedName("user_id")
    var userId: String? = null,

    @field:SerializedName("account_id")
    var accountId: String? = null,

    @field:SerializedName("raised_by_id")
    var raisedById: String? = null,

    @field:SerializedName("inspection_id")
    var inspectionId: String? = null,

    @field:SerializedName("line_item_id")
    var lineItemId: String? = null,

    @field:SerializedName("category_id")
    var categoryId: String? = null,


    @field:SerializedName("section_id")
    val sectionId: String? = null,

    @field:SerializedName("chi_survey_response_id")
    val chiSurveyResponseId: String? = null,

    @field:SerializedName("timezone_config_id")
    val timezoneConfigId: String? = null,

    @field:SerializedName("region_id")
    val regionId: String? = null,


    @field:SerializedName("private")
    var jsonMemberPrivate: Boolean? = null,

    @field:SerializedName("subject")
    var subject: String? = null,

    @field:SerializedName("created_at")
    var createdAt: String? = null,

    @field:SerializedName("due_on")
    var dueOn: String? = null,

    @field:SerializedName("mode")
    var mode: String? = null,

    @field:SerializedName("updated_at")
    var updatedAt: String? = null,


    @field:SerializedName("ticket_created_for_inspection")
    var ticketCreatedForInspection: Boolean? = null,


    @field:SerializedName("elapsed_days")
    val elapsedDays: String? = null,


    @field:SerializedName("chi_ticket")
    val chiTicket: Boolean? = null,

    @field:SerializedName("private_ticket")
    var privateTicket: Boolean? = null,


    @field:SerializedName("end_time")
    val endTime: String? = null,

    @field:SerializedName("emails_sent_to_count")
    val emailsSentToCount: Int? = null,

    @field:SerializedName("isDeficient")
    val isDeficient: Boolean? = null,


    @field:SerializedName("message")
    var message: String? = null,

    @field:SerializedName("priority")
    var priority: String? = null,

    @field:SerializedName("start_time")
    val startTime: String? = Date().convertToUtcTzFormat(),


    @field:SerializedName("active_status")
    val activeStatus: String? = null,

    @field:SerializedName("status")
    var status: String? = null,

    @field:SerializedName("is_sync")
    var isSync: Boolean = true,

    //@field:SerializedName("category")
    var categoryItem: Category? = null,

    @field:SerializedName("user")
    val user: UserItem? = null,

    @field:SerializedName("account")
    var accountInfo: AccountsInfoItem? = null,

    @field:SerializedName("requestor_user")
    val requestorUser: UserItem? = null,

    @field:SerializedName("comments_attributes")
    var commentsAttributes: ArrayList<CommentAttributeItem>? = null,

    @field:SerializedName("attachments_attributes")
    var attachmentsAttributes: List<AttachmentsAttributesItem>? = null,
    @field:SerializedName("attachments")
    var attachmentPath: List<Photopath>? = null,
    @field:SerializedName("pegassure_feedback")
    var pegassureFeedback: PegassureFeedback? = null,
    @SerializedName("accepted_by")
    val acceptedby: PegassureAcceptedBy? = null,

    @SerializedName("resolved_user")
    val resolvedUser: PegassureAcceptedBy? = null,

    @field:SerializedName("history")
    var historyInfo: ArrayList<HistoryInfoItem>? = null,

    @field:SerializedName("pct")
    val pct: String? = null,

    @field:SerializedName("pctlogs")
    var pctlogs: ArrayList<PCTLogs>? = null,



    @field:SerializedName("items")
    var items: ArrayList<Item>?=null,

    @field:SerializedName("returnItems")
    var returnItems:kotlin.collections.ArrayList<ReturnedItems>?=null,

    @field:SerializedName("returnNewItems")
    var returnNewItem: kotlin.collections.ArrayList<ReturnNewItems>?=null,

    /* @field:SerializedName("items")
    var item: ArrayList<Items>?=null,*/

    @field:SerializedName("platform")
    val platform: String = "android",
    @field:SerializedName("accepted_at")
    val acceptedAt: String ? = null,


    @field:SerializedName("priority_ticket")
    val priorityTicket:Boolean?=null,

    @field:SerializedName("pegassure_feedback_id")
    val pegassureFeedbackId:String?=null,

    @field:SerializedName("cancelled_by")
    val cancelledBy: CancelledBy?=null,

    @field:SerializedName("manager_id")
    var managerId :String?=null,

    @field:SerializedName("approver_id")
    var approverId :String?=null,

    @field:SerializedName("supervisor_id")
    var supervisorId:String?=null,
    @field:SerializedName("is_emergency")
    var isEmergency:Boolean?=false,

    @field:SerializedName("location_id")
    var locationId:String?=null,

    @field:SerializedName("app_updated_on")
    var appUpdatedOn:String?=null,

    @field:SerializedName("updated_on")
    var updatedOn:String ?=null,

    @field:SerializedName("updated_by")
    var updatedBy : UpdatedBy?= UpdatedBy(),

    @field:SerializedName("delivery")
    var delivery: Delivery?=null,

    @field:SerializedName("is_extras")
    var is_extras :Boolean?=null,

    @field:SerializedName("ticket_event_id")
    var ticketEventId:String?=null,
    @SerializedName("delivery_at"   ) var deliveryAt   : String?              = null,
    @SerializedName("creator_id"    ) var creatorId    : String?              = null,
    @SerializedName("creator"       ) var creator      : Creator?=null,
    @SerializedName("manager"       ) var manager      : Manager?=null,
    @SerializedName("fulfillmentManager") var fulfillmentManager :FullFilmentManager?=null,
    @SerializedName("approver"      ) var approver     : Approver?=null,
    @SerializedName("supervisor"    ) var supervisor   : Supervisor?=null,
    @SerializedName("status_log"    ) var statusLog    : ArrayList<StatusLog> = arrayListOf(),
    @SerializedName("location") var location: Locations ?=null,
    @SerializedName("createdBy") var createdBy: CreatedBy ?=null
    ) {
    override fun equals(other: Any?): Boolean {
        other?.let {
            if (it is TicketItem && it.id != null && this.id != null) {
                return it.id == this.id
            }
        }
        return super.equals(other)
    }

    fun toBackgroundSyncRequestJson(isCreate: Boolean): JSONObject {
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

        if (jsonObject.has("priority_ticket")){
            if (priorityTicket!=true) {
                jsonObject.remove("pegassure_feedback")
            }
        }

        if (isCreate) {
            jsonObject.remove("attachments_attributes")
            jsonObject.remove("chi_ticket")
            jsonObject.remove("isDeficient")
            jsonObject.remove("chi_survey_response_id")
            jsonObject.remove("timezone_config_id")
            jsonObject.remove("raised_by_id")
            jsonObject.remove("status")
            jsonObject.remove("comments_attributes")
            jsonObject.remove("is_emergency")
            jsonObject.remove("items")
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

        }


        else {
            jsonObject.put("attachments_attributes", attachmentsAttributes?.toRequestJson())
            jsonObject.put("comments_attributes", commentsAttributes?.toRequestJson())
            jsonObject.remove("is_emergency")
            jsonObject.remove("items")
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
        }

        if (jsonObject.has("due_on")&&!(jsonObject.get("due_on").toString().equals("null"))) {
            val dueOn = DateHelper.getDueOnDateIfTzString(jsonObject.getString("due_on"), null)
            dueOn?.let {
                jsonObject.put("due_on", dueOn.convertDateToUTCServerFormat())
            }
        }
        else{
            jsonObject.put("due_on",null)
        }
        if (id?.contains("loc_") ?: false) {
            jsonObject.remove("id")
        }
        val returnObject = jsonObject.removeNulls()
        return returnObject
    }


    fun toRequestJson(isCreate: Boolean,isInventoryTicket:Boolean): JSONObject {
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

        if (jsonObject.has("priority_ticket")){
            if (priorityTicket!=true) {
                jsonObject.remove("pegassure_feedback")
            }
        }

        if (isCreate&&!isInventoryTicket) {
            jsonObject.remove("attachments_attributes")
            jsonObject.remove("chi_ticket")
            jsonObject.remove("isDeficient")
            jsonObject.remove("chi_survey_response_id")
            jsonObject.remove("timezone_config_id")
            jsonObject.remove("raised_by_id")
            jsonObject.remove("status")
            jsonObject.remove("comments_attributes")
            jsonObject.remove("is_emergency")
            jsonObject.remove("items")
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

        }

        if (isCreate &&isInventoryTicket) {
            jsonObject.remove("attachments_attributes")
            jsonObject.remove("chi_ticket")
            jsonObject.remove("isDeficient")
            jsonObject.remove("chi_survey_response_id")
            jsonObject.remove("timezone_config_id")
            jsonObject.remove("raised_by_id")
            jsonObject.remove("status")
            jsonObject.remove("comments_attributes")
            jsonObject.remove("platform")
            jsonObject.remove("start_time")
            jsonObject.remove("updated_by")
            jsonObject.remove("updated_on")
            jsonObject.remove("app_updated_on")
            jsonObject.remove("status_log")

        }


        else {
           // jsonObject.put("attachments_attributes", attachmentsAttributes?.toRequestJson())
          //  jsonObject.put("comments_attributes", commentsAttributes?.toRequestJson())
            jsonObject.remove("is_emergency")
            jsonObject.remove("items")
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
        }

        if (jsonObject.has("due_on")&&!(jsonObject.get("due_on").toString().equals("null"))) {
            val dueOn = DateHelper.getDueOnDateIfTzString(jsonObject.getString("due_on"), null)
            dueOn?.let {
                jsonObject.put("due_on", dueOn.convertDateToUTCServerFormat())
            }
        }
        else{
            jsonObject.put("due_on",null)
        }
        if (id?.contains("loc_") ?: false) {
            jsonObject.remove("id")
        }
        val returnObject = jsonObject.removeNulls()
        return returnObject
    }

    fun toRequestAssociateInventoryJson():JSONObject {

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

        if (jsonObject.has("attachments")){
            jsonObject.remove("id")
            jsonObject.remove("photo_urls")
        }




        if (jsonObject.has("priority_ticket")) {
            if (priorityTicket != true) {
                jsonObject.remove("pegassure_feedback")
            }
        }
        return jsonObject
    }



    fun toJsonObject(): JSONObject {
        val string = JsonUtils.toJson(this)
        return JSONObject(string)
    }

    private var readableDueTime: String? = null

    fun parseReadableDueTime(needTime: Boolean): String {

        if (readableDueTime == null && dueOn != null) {
            val timezoneType = TimeZoneType.from(
                accountInfo?.timezone ?: ""
            )
            val dayLightCalculation =DateHelper.dayLightCodeCalcualtion(accountInfo?.timezone?:"",dueOn?:"")

            val date =if(dayLightCalculation) DateHelper.getReadableDate(
                dueOn ?: "",
                timezoneType
            ) + " (${timezoneType.dayLightTimeCode})" else DateHelper.getReadableDate(
                dueOn ?: "",
                timezoneType
            ) + " (${timezoneType.code})"

            readableDueTime = date
        }
        if (needTime)
            return readableDueTime ?: ""
        else {
            val splits = readableDueTime?.split(" ")
            if(splits?.size ?: 0 > 3){
                return "${splits?.get(0)} ${splits?.get(3)}"
            }else {
                return splits?.get(0) ?: ""
            }
        }
    }


    private var readableCreateTime: String? = null

    fun parseReadableCreatedTime(needTime: Boolean): String {

        if (readableCreateTime == null && createdAt != null) {
            val timezoneType = TimeZoneType.from(
                accountInfo?.timezone ?: ""
            )
            val dayLightCalculation =DateHelper.dayLightCodeCalcualtion(accountInfo?.timezone?:"",createdAt?:"")
            val date =if (dayLightCalculation)DateHelper.getReadableTicketDate(
                createdAt ?: "",
                timezoneType
            ) + " (${timezoneType.dayLightTimeCode})" else DateHelper.getReadableTicketDate(
                createdAt ?: "",
                timezoneType
            ) + " (${timezoneType.code})"



            readableCreateTime = date       }
        if (needTime)
            return readableCreateTime ?: ""
        else {
            val splits = readableCreateTime?.split(" ")
            if(splits?.size ?: 0 > 3){
                return "${splits?.get(0)} ${splits?.get(3)}"
            }else
                return splits?.get(0) ?: ""
        }
    }

    private var readableUpdateTime: String? = null

    fun parseReadableUpdatedTime(needTime: Boolean): String {

        if (readableUpdateTime == null && updatedAt != null) {
            val timezoneType = TimeZoneType.from(
                accountInfo?.timezone ?: ""
            )
            val dayLightCalculation =DateHelper.dayLightCodeCalcualtion(accountInfo?.timezone?:"",updatedAt?:"")
            val date =if (dayLightCalculation)DateHelper.getReadableTicketDate(
                updatedAt ?: "",
                timezoneType
            ) + " (${timezoneType.dayLightTimeCode})" else DateHelper.getReadableTicketDate(
                updatedAt ?: "",
                timezoneType
            ) + " (${timezoneType.code})"

            readableUpdateTime = date
        }
        if (needTime)
            return readableUpdateTime ?: ""
        else {
            val splits = readableUpdateTime?.split(" ")
            if(splits?.size ?: 0 > 3){
                return "${splits?.get(0)} ${splits?.get(3)}"
            }else
                return splits?.get(0) ?: ""
        }
    }

    fun parseReadableUpdatedOnTime(needTime: Boolean): String {

        if (readableUpdateTime == null && updatedOn != null) {
            val timezoneType = TimeZoneType.from(
                accountInfo?.timezone ?: ""
            )
            readableUpdateTime = DateHelper.getReadableTicketDate(
                updatedOn ?: "",
                timezoneType
            ) + " (${timezoneType.code})"
        }
        if (needTime)
            return readableUpdateTime ?: ""
        else {
            val splits = readableUpdateTime?.split(" ")
            if(splits?.size ?: 0 > 3){
                return "${splits?.get(0)} ${splits?.get(3)}"
            }else
                return splits?.get(0) ?: ""
        }
    }



    fun toEntity(): TicketEntity {
        return TicketEntity(
            id,
            userId,
            accountId,
            raisedById,
            inspectionId,
            lineItemId,
            categoryId,
            sectionId,
            chiSurveyResponseId,
            timezoneConfigId,
            regionId,
            jsonMemberPrivate ?: false,
            subject,
            createdAt,
            dueOn,
            mode,
            updatedAt,
            ticketCreatedForInspection ?: false,
            elapsedDays,
            chiTicket ?: false,
            privateTicket ?: false,
            endTime,
            emailsSentToCount,
            isDeficient ?: false,
            message,
            priority,
            startTime,
            activeStatus,
            status,
            isSync,
            ticketEventId?:""
        )
    }
}



fun TicketWithAllAttributes.fromEntity(): TicketItem {
    val list = arrayListOf<CommentAttributeItem>()
    commentsAttributes?.let {
        list.addAll(it.map { it.fromEntity() })
    }
    return TicketItem(
        ticket.id,
        ticket.user_id,
        ticket.account_id,
        ticket.raised_by_id,
        ticket.inspection_id,
        ticket.line_item_id,
        ticket.category_id,
        ticket.section_id,
        ticket.chi_survey_response_id,
        ticket.timezone_config_id,
        ticket.region_id,
        ticket.is_private,
        ticket.subject,
        ticket.created_at,
        ticket.due_on,
        ticket.mode,
        ticket.updated_at,
        ticket.ticket_created_for_inspection,
        ticket.elapsed_days,
        ticket.chi_ticket,
        ticket.private_ticket ?: false,
        ticket.end_time,
        ticket.emails_sent_to_count,
        ticket.is_deficient,
        ticket.message,
        ticket.priority,
        ticket.start_time,
        ticket.active_status,
        ticket.status,
        ticket.is_sync,
        category?.fromEntity(),
        user?.fromEntityToUserItem(),
        accountInfo?.fromEntity(),
        requestorUser?.fromEntityToUserItem(),
        list,
        attachmentAttributes?.map { it.fromEntity() })
}