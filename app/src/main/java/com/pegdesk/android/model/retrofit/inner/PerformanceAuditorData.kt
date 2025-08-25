package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName
import com.pegdesk.android.convertDateToUtcTZFormat
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.PerformanceAuditorEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.PerformanceAuditorMainTableEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.PerformanceAuditorSectionEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.PerformanceAuditorSectionLineItemEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.PerformanceAuditDataWithQuestions
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.PerformanceAuditorSectionWithLineAndMain
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.PerformanceAuditorWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.model.response.UserData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.fromEntity
import com.pegdesk.android.repository.com.pegdesk.android.model.response.fromEntityToUserData
import java.util.Date

data class PerformanceAuditorData(
    @SerializedName("id") val id: String,
    @SerializedName("user_id") val userId: String?,
    @SerializedName("last_step") val lastStep: Int?,
    @SerializedName("active_status") val activeStatus: String?,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("updated_at") val updatedAt: String?,
    @SerializedName("account_id") val accountId: String?,
    @SerializedName("status") val status: String?,
    @SerializedName("submitted_by") val submittedBy: UserData?,
    @SerializedName("account") val account: com.pegdesk.android.repository.com.pegdesk.android.model.response.AccountData?,
    @SerializedName("auditorSections") val auditorSections: List<AuditorSection>?,
) {
    fun toEntity(isSync: Boolean): PerformanceAuditorWithAllAttributes {
        val performanceAuditEntity = PerformanceAuditorEntity(
            id,
            userId,
            lastStep,
            activeStatus ?: "active",
            createdAt ?: Date().convertDateToUtcTZFormat(),
            updatedAt ?: Date().convertDateToUtcTZFormat(),
            status ?:"", accountId?:"",
            isSync
        )
        val submittedBy = submittedBy?.toEntity()
        val sectionsList = auditorSections?.map { it.toEntity() }
        return PerformanceAuditorWithAllAttributes(
            performanceAuditEntity,
            submittedBy, account?.toEntity(),
            sectionsList
        )
    }
}

fun PerformanceAuditorWithAllAttributes.fromEntity(): PerformanceAuditorData {

    return PerformanceAuditorData(performanceAuditorEntity.id,
        performanceAuditorEntity.user_id,
        performanceAuditorEntity.last_step,
        performanceAuditorEntity.active_status,
        performanceAuditorEntity.created_at,
        performanceAuditorEntity.updated_at,
        performanceAuditorEntity.account_id,
        performanceAuditorEntity.status,
        submittedBy?.fromEntityToUserData(), account?.fromEntity(),
        sections?.map { it.fromEntity() },)
}


data class AuditorSection(
    @SerializedName("id") val id: String,
    @SerializedName("auditor_id") val auditorId: String,
    @SerializedName("auditor_main_table_id") val auditorMainTableId: String?,
    @SerializedName("sort") val sort: Int?,
    @SerializedName("active_status") val activeStatus: String?,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("updated_at") val updatedAt: String?,
    @SerializedName("auditorMainTable") val auditorMainTable: AuditorMainTable?,
    @SerializedName("auditorSectionsLineItems") val auditorSectionsLineItems: ArrayList<AuditorSectionLineItemList>

) {
    fun toEntity(): PerformanceAuditorSectionWithLineAndMain {
        val auditorSection = PerformanceAuditorSectionEntity(
            id,
            auditorId,
            auditorMainTableId,
            sort,
            activeStatus ?: "active",
            createdAt ?: Date().convertDateToUtcTZFormat(),
            updatedAt ?: Date().convertDateToUtcTZFormat()
        )
        val auditorMain = auditorMainTable?.toEntity()
        val auditorLineItems = auditorSectionsLineItems.map { it.toEntity() }
        return PerformanceAuditorSectionWithLineAndMain(
            auditorSection,
            auditorMain,
            auditorLineItems
        )
    }

}

fun PerformanceAuditorSectionWithLineAndMain.fromEntity(): AuditorSection {
    return AuditorSection(
        performanceAuditorSectionEntity.id,
        performanceAuditorSectionEntity.auditor_id,
        performanceAuditorSectionEntity.auditor_main_table_id,
        performanceAuditorSectionEntity.sort,
        performanceAuditorSectionEntity.active_status,
        performanceAuditorSectionEntity.created_at,
        performanceAuditorSectionEntity.updated_at,
        performanceAuditorMainTableEntity?.fromEntity(),
        ArrayList(lineItems.map { it.fromEntity() })
    )
}

data class AuditorSectionLineItemList(
    @SerializedName("id") val id: String? = null,
    @SerializedName("auditor_sections_id") val auditorSectionsId: String? = null,
    @SerializedName("auditor_main_question_id") val auditorMainQuestionId: String? = null,
    @SerializedName("sort") val sort: Int? = null,
    @SerializedName("is_checked") val isChecked: Boolean? = null,
    @SerializedName("value") val value: Double? = null,
    @SerializedName("notes") val notes: String? = null,
    @SerializedName("active_status") val activeStatus: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null,
    @SerializedName("auditor_sections_category_id") val auditorSectionsCategoryId: String? = null
) {
    fun toEntity(): PerformanceAuditorSectionLineItemEntity {
        return PerformanceAuditorSectionLineItemEntity(
            id ?: "",
            auditorSectionsId,
            auditorMainQuestionId,
            sort,
            isChecked,
            value,
            notes,
            activeStatus ?: "active",
            createdAt ?: Date().convertDateToUtcTZFormat(),
            updatedAt ?: Date().convertDateToUtcTZFormat(),
            auditorSectionsCategoryId
        )
    }
}

fun PerformanceAuditorSectionLineItemEntity.fromEntity(): AuditorSectionLineItemList {
    return AuditorSectionLineItemList(
        id,
        auditor_sections_id,
        auditor_main_question_id,
        sort,
        is_checked,
        value,
        notes,
        active_status,
        created_at,
        updated_at,
        auditor_sections_category_id
    )
}


data class AuditorMainTable(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String?,
    @SerializedName("description") val description: String?,
    @SerializedName("audit_type") val auditType: String?,
    @SerializedName("sort") val sort: Int?,
    @SerializedName("active_status") val activeStatus: String?,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("updated_at") val updatedAt: String?
) {
    fun toEntity(): PerformanceAuditorMainTableEntity {
        return PerformanceAuditorMainTableEntity(
            id,
            title,
            description,
            auditType,
            sort,
            activeStatus ?: "active",
            createdAt ?: Date().convertDateToUtcTZFormat(),
            updatedAt ?: Date().convertDateToUtcTZFormat()
        )
    }
}

fun PerformanceAuditorMainTableEntity.fromEntity(): AuditorMainTable {
    return AuditorMainTable(
        id,
        title,
        description,
        audit_type,
        sort,
        active_status,
        created_at,
        updated_at
    )
}

fun PerformanceAuditorWithAllAttributes.toCreateJson(): JsonObject {
    val jsonObject = JsonObject()
    val dataObject = JsonObject()

    dataObject.addProperty("last_step", this.performanceAuditorEntity.last_step)
    dataObject.addProperty("account_id", this.performanceAuditorEntity.account_id)

    val auditorSectionsArray = JsonArray()
    this.sections?.forEach { sectionData ->
        val auditorSectionObject = JsonObject()
        auditorSectionObject.addProperty(
            "mainTableId",
            sectionData.performanceAuditorSectionEntity.auditor_main_table_id
        )
        auditorSectionObject.addProperty("sort", sectionData.performanceAuditorSectionEntity.sort)

        val lineItemsArray = JsonArray()

        sectionData.lineItems.forEach { lineItem ->
            val lineItemObject = JsonObject()
            lineItemObject.addProperty(
                "mainQuestionId",
                lineItem.auditor_main_question_id
            )
            lineItemObject.addProperty("is_checked", lineItem.is_checked)
            lineItemObject.addProperty("notes", lineItem.notes)
            lineItemObject.addProperty("sort", lineItem.sort)
            lineItemsArray.add(lineItemObject)
        }

        auditorSectionObject.add("auditorSectionsLineItems", lineItemsArray)
        auditorSectionsArray.add(auditorSectionObject)
    }
    dataObject.add("auditorSections", auditorSectionsArray)
    jsonObject.add("data", dataObject)
    return jsonObject
}

fun PerformanceAuditorWithAllAttributes.toUpdateJson(): JsonObject {
    val jsonObject = JsonObject()
    val dataObject = JsonObject()

    dataObject.addProperty("id", this.performanceAuditorEntity.id.toInt())
    dataObject.addProperty("account_id", this.performanceAuditorEntity.account_id)

    val auditorSectionsArray = JsonArray()
    this.sections?.forEach { sectionItem ->
        val auditorSectionObject = JsonObject()
        auditorSectionObject.addProperty("auditor_id", this.performanceAuditorEntity.id.toInt())
        auditorSectionObject.addProperty(
            "auditor_main_table_id",
            sectionItem.performanceAuditorSectionEntity.auditor_main_table_id
        )
        auditorSectionObject.addProperty("sort", sectionItem.performanceAuditorSectionEntity.sort)

        val sectionId = sectionItem.performanceAuditorSectionEntity.id.toIntOrNull()
        sectionId?.let {
            auditorSectionObject.addProperty("id", it)
        }

        val lineItemsArray = JsonArray()
        sectionItem.lineItems.forEach { lineItem ->
            val lineItemObject = JsonObject()
            val lineItemId = lineItem.id.toIntOrNull()
            lineItemId?.let {
                lineItemObject.addProperty("id", it)
            }
            lineItemObject.addProperty(
                "auditor_main_question_id",
                lineItem.auditor_main_question_id
            )
            lineItemObject.addProperty("is_checked", lineItem.is_checked)
            lineItemObject.addProperty("notes", lineItem.notes)
            lineItemObject.addProperty("sort", lineItem.sort)
            lineItemsArray.add(lineItemObject)
        }

        auditorSectionObject.add("auditorSectionsLineItems", lineItemsArray)
        auditorSectionsArray.add(auditorSectionObject)

    }
    dataObject.add("auditorSections", auditorSectionsArray)
    jsonObject.add("data", dataObject)
    return jsonObject
}