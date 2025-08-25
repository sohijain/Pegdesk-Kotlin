package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.database.InspectionEntity
import com.pegdesk.android.database.entities.AttachmentEntity
import com.pegdesk.android.database.entities.combined.InspectionWithInspectionForm
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.utils.JsonUtils
import org.json.JSONObject
import java.util.*

data class InspectionItem(

    @field:SerializedName("id")
    var id: String = PegDeskApp.getLocalID(),

    @field:SerializedName("account_id")
    val accountId: String? = null,

    @field:SerializedName("child_inspection_form_id")
    var childInspectionFormId: String? = null,

    @field:SerializedName("private")
    val isPrivate: Boolean? = null,

    @field:SerializedName("created_at")
    val createdAt: String? = null,

    @field:SerializedName("mode")
    val mode: String? = null,

    @field:SerializedName("score")
    val score: Int? = null,

    @field:SerializedName("date_filter")
    val dateFilter: Boolean? = null,

    @field:SerializedName("qqv_status")
    var qqvStatus: String? = null,

    @field:SerializedName("updated_at")
    var updatedAt: String? = null,

    @field:SerializedName("feedback_status")
    var feedbackStatus: Boolean? = null,

    @field:SerializedName("app_created_at")
    val appCreatedAt: String? = null,

    @field:SerializedName("timezone_config_id")
    val timezoneConfigId: String? = null,

    @field:SerializedName("end_time")
    var endTime: String? = null,

    @field:SerializedName("start_time")
    var startTime: String? = null,


    @field:SerializedName("active_status")
    var activeStatus: String? = null,

    @field:SerializedName("customer_status")
    val customerStatus: Boolean? = null,

    @field:SerializedName("updated")
    var updated: Boolean? = null,

    @field:SerializedName("platform")
    val platform: String = "android",
    @field:SerializedName("review_notes")
    var reviewNotes: String? = null,

    @field:SerializedName("is_sync")
    var isSync: Boolean = true,

    @field:SerializedName("inspected_by")
    val inspectedBy: InspectedBy? = null,

    @field:SerializedName("inspection_form")
    var inspectionForm: InspectionFormItem? = null,

    @field:SerializedName("account_info")
    val accountInfo: AccountsInfoItem? = null,

    @field:SerializedName("feedback")
    var feedback: FeedbackItem? = null,

    @field:SerializedName("quotes")
    val quotes: List<QuoteItem?>? = null,
    @field:SerializedName("address")
    var address: InspectionAddresses? = null,
    @field:SerializedName("attachments")
    var notesattachmentPath: List<AttachmentsAttributesItem>? = null,

    @field:SerializedName("attachment_paths")
    var attachmentPath: List<Photopath2>? = null,

    ) {

    val isDraftInspection: Boolean
        get() {
            return activeStatus?.equals("draft")?:false ||activeStatus?.equals("pending") ?: false
        }

    val checkItsDraftInsection:Boolean
    get() {
        return activeStatus?.equals("draft")?:false
    }


    override fun equals(other: Any?): Boolean {
        other?.let {
            if (it is InspectionItem && it.id != null && this.id != null) {
                return it.id == this.id
            }
        }
        return super.equals(other)
    }

    fun toRequestJson(): JSONObject {
        val string = JsonUtils.toJson(this)
        val jsonObject = JSONObject(string)
        jsonObject.remove("updated_at")
        jsonObject.remove("created_at")
        jsonObject.remove("readableEndTime")
        jsonObject.put("platform", "android")

        // ✅ FIX: Smart cast safe address handling
        val addressValue = address
        if (addressValue != null) {
            jsonObject.put("address", addressValue.toRequestJson())
        } else {
            jsonObject.remove("address")
        }

        jsonObject.remove("is_sync")
        if (!jsonObject.has("feedback")) {
            jsonObject.put("feedback", JSONObject())
        }

        // ✅ FIX: Smart cast safe inspection_form handling
        val inspectionFormValue = inspectionForm
        if (inspectionFormValue != null) {
            jsonObject.put("inspection_form", inspectionFormValue.toRequestJson())
        } else {
            jsonObject.remove("inspection_form")
        }

        return jsonObject
    }

    fun toEntity(): InspectionEntity {
        return InspectionEntity(
            id,
            accountId,
            childInspectionFormId,
            timezoneConfigId,
            isPrivate,
            createdAt,
            mode,
            score,
            dateFilter,
            qqvStatus,
            updatedAt,
            feedbackStatus,
            appCreatedAt,
            endTime,
            startTime,
            activeStatus,
            customerStatus,
            updated,
            isSync,
            inspectedBy?.id,
            address?.startLocation?.id,
            address?.endLocation?.id,
            platform,reviewNotes)

    }

    fun isRatingTypeOther(): Boolean {
        return inspectionForm?.sectionsAttributes?.filter { it.lineItemsAttributes != null }
            ?.flatMap { it.lineItemsAttributes!! }?.any {
                it.ratingType?.name?.lowercase(
                    Locale.getDefault()
                ).equals("other")
            } ?: false
    }

    private var readableEndTime: String? = null

    fun parseReadableEndTime(needTime: Boolean): String {


        if (readableEndTime == null && endTime != null) {
            val timezoneType = TimeZoneType.from(
                accountInfo?.timezone ?: ""
            )
            val dayLightCalculation =DateHelper.dayLightCodeCalcualtionInspection(accountInfo?.timezone?:"",appCreatedAt?:"")
            val date =if(dayLightCalculation) DateHelper.getReadableDate(
                appCreatedAt ?: "",
                timezoneType
            ) + " (${timezoneType.dayLightTimeCode})" else DateHelper.getReadableDate(
                appCreatedAt ?: "",
                timezoneType
            ) + " (${timezoneType.code})"
            readableEndTime =date
        }
        if (needTime)
            return readableEndTime ?: ""
        else {
            val splits = readableEndTime?.split(" ")
            if (splits?.size ?: 0 > 3) {
                return "${splits?.get(0)} ${splits?.get(3)}"
            } else
                return splits?.get(0) ?: ""
        }
    }
}




fun InspectionEntity.fromEntity(): InspectionItem {
    return InspectionItem(
        id,
        account_id,
        child_inspection_form_id,
        is_private,
        created_at,
        mode,
        score,
        date_filter,
        qqv_status,
        updated_at,
        feedback_status,
        app_created_at,
        timezone_config_id,
        end_time,
        start_time,
        active_status,
        customer_status,
        updated
    )
}

fun InspectionWithInspectionForm.fromEntity(): InspectionItem {
    return InspectionItem(
        inspection.id,
        inspection.account_id,
        inspection.child_inspection_form_id,
        inspection.is_private,
        inspection.created_at,
        inspection.mode,
        inspection.score,
        inspection.date_filter,
        inspection.qqv_status,
        inspection.updated_at,
        inspection.feedback_status,
        inspection.app_created_at,
        inspection.timezone_config_id,
        inspection.end_time,
        inspection.start_time,
        inspection.active_status,
        inspection.customer_status,
        inspection.updated,
        inspection.platform ?: "android",
        inspection.reviewNotes,
        inspection.is_sync,
        inspectedBy?.fromEntity(),
        inspectionForm?.fromEntity(),
        accountInfo?.fromEntity(),
        feedback?.fromEntity(),
        quotes = null,
        address = InspectionAddresses.getFromEntity(startLocation, endLocation),
       attachmentAttributes?.map { it.fromEntity() }
    )


}