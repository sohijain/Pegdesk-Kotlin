package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import android.util.Log
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.CollectionSpecialistDataEntities
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.SelfAuditAllQuestionsEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.SelfAuditCollectionDataWithQuestions

data class CollectionSpecialistData(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String?,
    @SerializedName("description") val description: String?,
    @SerializedName("audit_type") val audit_type: String?,
    @SerializedName("sort") val sort: Int?,
    @SerializedName("active_status") val active_status: String?,
    @SerializedName("created_at") val created_at: String?,
    @SerializedName("updated_at") val updated_at: String?,
    @SerializedName("questions") val questions: List<SelfAuditAllQuestions>? = null
) {
    fun toEntity(is_sync: Boolean = true): CollectionSpecialistDataEntities {
        return CollectionSpecialistDataEntities(
            id.toString(),
            title,
            description,
            audit_type,
            sort,
            active_status!!,
            created_at!!,
            updated_at!!,
            is_sync
        )
    }

}


fun SelfAuditCollectionDataWithQuestions.fromEntity(): CollectionSpecialistData {
    return CollectionSpecialistData(this.entity.id,
        this.entity.title,
        this.entity.description,
        this.entity.audit_type,
        this.entity.sort,
        this.entity.active_status,
        this.entity.created_at,
        this.entity.updated_at,
        this.questions?.map { it.fromEntity() })
}

data class SelfAuditAllQuestions(
    @SerializedName("id") val id: String,
    @SerializedName("auditor_main_table_id") val auditor_main_table_id: String,
    @SerializedName("type") val type: String?,
    @SerializedName("question") val question: String?,
    @SerializedName("weight") val weight: List<String>?,
    @SerializedName("sort") val sort: Int?,
    @SerializedName("created_at") val created_at: String?,
    @SerializedName("updated_at") val updated_at: String?,
    @SerializedName("active_status") val active_status: String?,
    var answer: SelfAuditQuestionAnswer? = null
) {
    fun toEntity(): SelfAuditAllQuestionsEntity {
        return SelfAuditAllQuestionsEntity(
            id,
            auditor_main_table_id,
            type,
            question,
            weight,
            sort,
            active_status,
            created_at,
            updated_at
        )
    }

}

fun SelfAuditAllQuestionsEntity.fromEntity(): SelfAuditAllQuestions {
    return SelfAuditAllQuestions(
        this.id, this.auditor_main_table_id, this.type, this.question,
        this.weight, this.sort, this.active_status, this.created_at, this.updated_at, null
    )
}


data class SelfAuditQuestionAnswer(
    val lineItemId: String?,
    @SerializedName("auditor_sections_id") val auditorSectionsId: String?,
    @SerializedName("auditor_main_question_id") val auditorMainQuestionId: String?,
    @SerializedName("auditor_sections_category_id") val auditor_sections_category_id: String?,
    @SerializedName("is_checked") var isChecked: Boolean?,
    @SerializedName("notes") var notes: String?,
)

fun createCreateJsonForSelfAudit(
    selfAuditData: CreateSelfAuditData, auditQuestionDataList: List<CollectionSpecialistData>
): JsonObject {

    val coreMapsData = JsonObject()
    val createSelfAuditJsonObject = JsonObject()
    createSelfAuditJsonObject.addProperty("customer_id", selfAuditData.customer_id)
    createSelfAuditJsonObject.addProperty("info", selfAuditData.info)
    createSelfAuditJsonObject.addProperty("location", selfAuditData.location)
    createSelfAuditJsonObject.addProperty("account_id", selfAuditData.account_id)
    val auditorSectionsArray = JsonArray()

    auditQuestionDataList.forEach { auditQuestion ->
        val auditorSectionsObject = JsonObject()
        val auditorMainTablePresent =
            auditQuestion.questions?.find { it.answer != null && it.answer!!.isChecked != null }
        auditorMainTablePresent?.let {
            auditorSectionsObject.addProperty("auditor_main_table_id", it.auditor_main_table_id)
        }
        auditorSectionsObject.addProperty("sort", auditQuestion.sort) // Sort starts from 1
        val auditorSectionsLineItemsArray = JsonArray()

        auditQuestion.questions?.forEach { auditQuestionInner->
            val auditorSectionsLineItemsObject = JsonObject()
            auditorSectionsLineItemsObject.addProperty("auditor_main_question_id", auditQuestionInner.id)
            auditorSectionsLineItemsObject.addProperty("sort", auditQuestionInner.sort)
            auditorSectionsLineItemsObject.addProperty("is_checked", auditQuestionInner.answer?.isChecked)
            auditorSectionsLineItemsObject.addProperty("notes", auditQuestionInner.answer?.notes)
            auditorSectionsLineItemsArray.add(auditorSectionsLineItemsObject)
            auditorSectionsObject.add(
                "auditorSectionsLineItems",
                auditorSectionsLineItemsArray
            )
        }

        Log.d("auditorData", "auditorSectionsLineItems" + auditorSectionsLineItemsArray)

        auditorSectionsArray.add(auditorSectionsObject)

    }
    createSelfAuditJsonObject.add("auditorSections", auditorSectionsArray)
    coreMapsData.add("data", createSelfAuditJsonObject)
    return coreMapsData
}

fun createUpdateJsonForSelfAudit(
    auditQuestionDataList: List<CollectionSpecialistData>,
    selfAuditItem: SelfAuditData
): JsonObject {
    val coreMapsData = JsonObject()
    val createSelfAuditJsonObject = JsonObject()
    createSelfAuditJsonObject.addProperty("id", selfAuditItem.id)
    createSelfAuditJsonObject.addProperty("user_id", selfAuditItem.user_id)
    createSelfAuditJsonObject.addProperty("customer_id", selfAuditItem.customer_id)
    createSelfAuditJsonObject.addProperty("info", selfAuditItem.info)
    createSelfAuditJsonObject.addProperty(
        "location",
        selfAuditItem.location
    )
    createSelfAuditJsonObject.addProperty("account_id", selfAuditItem.account_id)
    val auditorSectionsArray = JsonArray()

    auditQuestionDataList.forEach { auditQuestionData ->

        val mainTableIdFind =
            auditQuestionData.questions?.find { it.answer != null && it.answer?.isChecked != null }?.auditor_main_table_id

        mainTableIdFind.let { mainTableId ->
            val auditorSectionsObject = JsonObject()
            var auditorSectionObjectId : String? = null
            auditorSectionsObject.addProperty("auditor_main_table_id", mainTableId)
            auditorSectionsObject.addProperty("sort", auditQuestionData.sort) // Sort starts from 1

            val auditorSectionsLineItemsArray = JsonArray()

            auditQuestionData.questions?.forEach { auditQuestionInner ->
                val auditorSectionsLineItemsObject = JsonObject()
                auditQuestionInner.answer?.lineItemId?.let {
                    auditorSectionsLineItemsObject.addProperty("id", it)
                }
                auditQuestionInner.answer?.auditorSectionsId?.let {
                    auditorSectionObjectId = it
                }
                auditorSectionsLineItemsObject.addProperty("auditor_id", selfAuditItem.id)
                auditorSectionsLineItemsObject.addProperty(
                    "auditor_main_question_id",
                    auditQuestionInner.id
                )
                auditorSectionsLineItemsObject.addProperty("sort", auditQuestionInner.sort)
                auditorSectionsLineItemsObject.addProperty(
                    "is_checked",
                    auditQuestionInner.answer?.isChecked
                )
                auditorSectionsLineItemsObject.addProperty(
                    "notes",
                    auditQuestionInner.answer?.notes
                )
                auditorSectionsLineItemsArray.add(auditorSectionsLineItemsObject)
            }


            // Put the auditorSectionsLineItemsArray outside the inner loop
            auditorSectionsObject.add("auditorSectionsLineItems", auditorSectionsLineItemsArray)
            auditorSectionObjectId?.let {
                auditorSectionsObject.addProperty("id",it )
            }

            Log.d("auditorData", "auditorSectionsLineItems" + auditorSectionsLineItemsArray)

            auditorSectionsArray.add(auditorSectionsObject)
        }

    }

    createSelfAuditJsonObject.add("auditorSections", auditorSectionsArray)
    coreMapsData.add("data", createSelfAuditJsonObject)
    return coreMapsData
}

