package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.convertDateToUTCServerFormat
import com.pegdesk.android.database.entities.TicketEntity
import com.pegdesk.android.database.entities.combined.TicketWithAllAttributes
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.response.Account
import com.pegdesk.android.model.response.Attachments
import com.pegdesk.android.model.retrofit.inner.*
import com.pegdesk.android.removeNulls
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.RemaindersEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.ScheduleTicketEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.ScheduleTicketWithAllAttributes
import com.pegdesk.android.utils.JsonUtils
import org.json.JSONObject

data class ScheduleTicketItem(

    @field:SerializedName("id")
    val id: String = PegDeskApp.getLocalID(),
    @SerializedName("subject") var subject: String? = null,
    @SerializedName("message") var message: String? = null,
    @SerializedName("priority") var priority: String? = null,
    @SerializedName("due_on") var dueOn: String? = null,
    @SerializedName("is_private") var isPrivate: Boolean? = null,
    @SerializedName("is_ticket_recur") var isTicketRecur: Boolean? = null,
    @SerializedName("title") var title: String? = null,
    @SerializedName("selected_week") var selectedWeek: String? = null,
    @SerializedName("selected_month") var selectedMonth: String? = null,
    @SerializedName("select_week") var selectWeek: String? = null,
    @SerializedName("start_date") var startDate: String? = null,
    @SerializedName("end_date") var endDate: String? = null,
    @SerializedName("is_recur") var isRecur: Boolean? = null,
    @SerializedName("frequency") var frequency: String? = null,
    @SerializedName("day") var day: String? = null,
    @SerializedName("area_id") var areaId: String? = null,
    @SerializedName("account_id") var accountId: String? = null,
    @SerializedName("created_by") var createdBy: CreatedBy,
    @SerializedName("assigned_to") var assignedTo: String? = null,
    @SerializedName("category") var category: String? = null,
    @SerializedName("active_status") var activeStatus: String? = null,
    @SerializedName("created_at") var createdAt: String? = null,
    @SerializedName("updated_at") var updatedAt: String? = null,
    @SerializedName("attachments") var attachmentsAttributes: List<AttachmentsAttributesItem>? = null,
    @SerializedName("reminders") var reminders: List<Reminders>?=null,
    @SerializedName("ticket_events") var ticketEvents: List<TicketEvents> ?=null,
    @SerializedName("account") var accountInfo: AccountsInfoItem? = null,
    @field:SerializedName("comments_attributes")
    var commentsAttributes: List<CommentAttributeItem>? = null,
    @field:SerializedName("mode")
    var mode: String? = null,
) {
    override fun equals(other: Any?): Boolean {
        other?.let {
            if (it is ScheduleTicketItem && it.id != null && this.id != null) {
                return it.id == this.id
            }
        }
        return super.equals(other)
    }

    fun toRequestJson(isCreate: Boolean): JSONObject {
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

        /* if (jsonObject.has("priority_ticket")){
             if (priorityTicket!=true)
                 jsonObject.remove("pegassure_feedback")
         }*/

        if (isCreate) {
            jsonObject.remove("attachments_attributes")
            jsonObject.remove("chi_ticket")
            jsonObject.remove("isDeficient")
            jsonObject.remove("chi_survey_response_id")
            jsonObject.remove("timezone_config_id")
            jsonObject.remove("raised_by_id")
            jsonObject.remove("status")
            jsonObject.remove("comments_attributes")
        } else {
            jsonObject.put("attachments_attributes", attachmentsAttributes?.toRequestJson())
            // jsonObject.put("comments_attributes", comme?.toRequestJson())
        }

        if (jsonObject.has("due_on") && !(jsonObject.get("due_on").toString().equals("null"))) {
            val dueOn = DateHelper.getDueOnDateIfTzString(jsonObject.getString("due_on"), null)
            dueOn?.let {
                jsonObject.put("due_on", dueOn.convertDateToUTCServerFormat())
            }
        } else {
            jsonObject.put("due_on", null)
        }
        if (id?.toString()?.contains("loc_") ?: false) {
            jsonObject.remove("id")
        }
        val returnObject = jsonObject.removeNulls()
        return returnObject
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
            readableDueTime = DateHelper.getReadableDate(
                dueOn ?: "",
                timezoneType
            ) + " (${timezoneType.code})"
        }
        if (needTime)
            return readableDueTime ?: ""
        else {
            val splits = readableDueTime?.split(" ")
            if (splits?.size ?: 0 > 3) {
                return "${splits?.get(0)} ${splits?.get(3)}"
            } else
                return splits?.get(0) ?: ""
        }
    }

    private var readableCreateTime: String? = null

    fun parseReadableCreatedTime(needTime: Boolean): String {

        if (readableCreateTime == null && createdAt != null) {
            val timezoneType = TimeZoneType.from(
                accountInfo?.timezone ?: ""
            )
            readableCreateTime = DateHelper.getReadableTicketDate(
                createdAt ?: "",
                timezoneType
            ) + " (${timezoneType.code})"
        }
        if (needTime)
            return readableCreateTime ?: ""
        else {
            val splits = readableCreateTime?.split(" ")
            if (splits?.size ?: 0 > 3) {
                return "${splits?.get(0)} ${splits?.get(3)}"
            } else
                return splits?.get(0) ?: ""
        }
    }

    private var readableUpdateTime: String? = null

    fun parseReadableUpdatedTime(needTime: Boolean): String {

        if (readableUpdateTime == null && updatedAt != null) {
            val timezoneType = TimeZoneType.from(
                accountInfo?.timezone ?: ""
            )
            readableUpdateTime = DateHelper.getReadableTicketDate(
                updatedAt ?: "",
                timezoneType
            ) + " (${timezoneType.code})"
        }
        if (needTime)
            return readableUpdateTime ?: ""
        else {
            val splits = readableUpdateTime?.split(" ")
            if (splits?.size ?: 0 > 3) {
                return "${splits?.get(0)} ${splits?.get(3)}"
            } else
                return splits?.get(0) ?: ""
        }
    }


    fun toEntity(): ScheduleTicketEntity {
        return ScheduleTicketEntity(
            id,
            subject,
            message,
            priority!!,
            dueOn,
            isPrivate,
            isTicketRecur,
            title?:"",
            selectedWeek?:"",
            selectedMonth?:"",
            selectWeek?:"",
            startDate?:"",
            endDate?:"",
            isRecur?:false,
            frequency?:"",
            day?:"",
            areaId?:"",
            accountId?:"",
            assignedTo?:"",
            category?:"",
            activeStatus?:"",
            createdAt?:"",
            updatedAt?:"",
            mode?:""

        )
    }


}


fun ScheduleTicketWithAllAttributes.fromEntity(): ScheduleTicketItem {

    return ScheduleTicketItem(
       ticket.id,
        ticket.subject,
        ticket.message,
        ticket.priority,
        ticket.due_on,
        ticket.is_private,
        ticket.is_ticket_recur,
        ticket.title,
        ticket.selected_week,
        ticket.selected_month,
        ticket.select_week,
        ticket.start_date,
        ticket.end_date,
        ticket.is_recur,
        ticket.frequency,
        ticket.day,
        ticket.area_id,
        ticket.account_id,
        createdByEntity?.fromEntity()?:CreatedBy(),
        ticket.assigned_to?:"",
        ticket.category?:"",
        ticket.active_status?:"",
        ticket.created_at?:"",
        ticket.updated_at?:"",
        attachmentAttributes?.map { it.fromEntity() },
        remaindersEntity?.map { it.fromEntity() },
        ticketEventsEntity?.map { it.fromEntity()},
        accountInfoEntity?.fromEntity(),
        commentsAttributes?.map { it.fromEntity() },
        ticket.mode?:"")
}

