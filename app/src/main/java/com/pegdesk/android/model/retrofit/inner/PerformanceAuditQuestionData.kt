package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.PerformanceAuditDataEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.PerformanceAuditQuestionEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.PerformanceAuditDataWithQuestions

data class PerformanceAuditData(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String?,
    @SerializedName("description") val description: String?,
    @SerializedName("audit_type") val auditType: String?,
    @SerializedName("sort") val sort: Int?,
    @SerializedName("account_id") var account_id: String?,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("questions") val questions: List<PerformanceAuditQuestion>? = null,

    ) {
    fun toEntity(): PerformanceAuditDataWithQuestions {
        val entity = PerformanceAuditDataEntity(
            id,
            title,
            description,
            auditType,
            sort,
            account_id,
            activeStatus,
            createdAt,
            updatedAt
        )
        val questionEntites = questions?.map { it.toEntity() }
        return PerformanceAuditDataWithQuestions(entity, questionEntites)
    }

    fun hasAtleastOneAnswer(): Boolean {
        questions?.let {
            val hasAnswers = it.filter { it.answer!=null && it.answer!!.isChecked!=null }.isNotEmpty()
            if(hasAnswers){
                return true
            }
        }
        return false
    }
}

fun PerformanceAuditDataWithQuestions.fromEntity(): PerformanceAuditData {
    return PerformanceAuditData(this.entity.id,
        this.entity.title,
        this.entity.description,
        this.entity.audit_type,
        this.entity.sort,
        this.entity.account_id,
        this.entity.active_status,
        this.entity.created_at,
        this.entity.updated_at,
        this.questions?.map { it.fromEntity() })
}

data class PerformanceAuditQuestion(
    @SerializedName("id") val id: String,
    @SerializedName("auditor_main_table_id") val auditorMainTableId: String,
    @SerializedName("type") val type: String?,
    @SerializedName("question") val question: String?,
    @SerializedName("weight") val weight: String?,
    @SerializedName("sort") val sort: Int?,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    var answer: PerformanceAuditQuestionAnswer?
) {
    fun toEntity(): PerformanceAuditQuestionEntity {
        return PerformanceAuditQuestionEntity(
            id,
            auditorMainTableId,
            type,
            question,
            weight,
            sort,
            activeStatus,
            createdAt,
            updatedAt
        )
    }
}


data class PerformanceAuditQuestionAnswer(
    val lineItemId: String?,
    @SerializedName("auditor_sections_id") val auditorSectionsId: String?,
    @SerializedName("auditor_main_question_id") val auditorMainQuestionId: String,
    @SerializedName("is_checked") var isChecked: Boolean?,
    @SerializedName("notes") var notes: String?,
)

fun PerformanceAuditQuestionEntity.fromEntity(): PerformanceAuditQuestion {
    return PerformanceAuditQuestion(
        this.id, this.auditor_main_table_id, this.type, this.question,
        this.weight, this.sort, this.active_status, this.created_at, this.updated_at, null
    )
}

fun convertPerformanceQuestionsToCreateRequestId(
    questionData: List<PerformanceAuditData>,
    lastEditedMainTableId: String,
    accountId: String
): JsonObject {
    val jsonObject = JsonObject()
    val dataObject = JsonObject()

    dataObject.addProperty("last_step", lastEditedMainTableId)
    dataObject.addProperty("account_id", accountId)

    val auditorSectionsArray = JsonArray()
    questionData.forEach {auditData->
        val auditorSectionObject = JsonObject()

        val needsUpdate = (auditData.questions?.filter { it.answer!=null && it.answer!!.isChecked !=null }?.size ?: 0) > 0
        if(needsUpdate){
            auditorSectionObject.addProperty("mainTableId",auditData.id)
            auditorSectionObject.addProperty("sort", auditData.sort)

            val lineItemsArray = JsonArray()

            auditData.questions!!.forEach {auditQuestion->
                auditQuestion.answer?.let {answer->
                    if(answer.isChecked!=null) {
                        val lineItemObject = JsonObject()
                        lineItemObject.addProperty("mainQuestionId", auditQuestion.id)
                        lineItemObject.addProperty("is_checked", answer.isChecked)
                        lineItemObject.addProperty("notes", answer.notes)
                        lineItemObject.addProperty("sort", auditQuestion.sort)
                        lineItemsArray.add(lineItemObject)
                    }
                }
            }

            auditorSectionObject.add("auditorSectionsLineItems", lineItemsArray)
            auditorSectionsArray.add(auditorSectionObject)
        }
    }
    dataObject.add("auditorSections", auditorSectionsArray)
    jsonObject.add("data", dataObject)
    return jsonObject

}


fun convertPerformanceQuestionsToUpdateRequestId(
    questionData: List<PerformanceAuditData>,
    performanceAuditoData: PerformanceAuditorData,
    accountId: String
): JsonObject {
    val jsonObject = JsonObject()
    val dataObject = JsonObject()

    dataObject.addProperty("id",performanceAuditoData.id.toInt())
    dataObject.addProperty("account_id", accountId)

    val auditorSectionsArray = JsonArray()
    questionData.forEach {auditData->
        val auditorSectionObject = JsonObject()

        val needsUpdate = (auditData.questions?.filter { it.answer!=null && it.answer!!.isChecked !=null }?.size ?: 0) > 0
        if(needsUpdate){

            var auditorSectionObjectId:String? = null
            auditorSectionObject.addProperty("auditor_id",performanceAuditoData.id)
            auditorSectionObject.addProperty("auditor_main_table_id",auditData.id)
            auditorSectionObject.addProperty("sort", auditData.sort)



            val lineItemsArray = JsonArray()

            auditData.questions!!.forEach {auditQuestion->
                auditQuestion.answer?.let {answer->
                    if(answer.isChecked!=null) {
                        val lineItemObject = JsonObject()
                        answer.lineItemId?.let {
                            lineItemObject.addProperty("id",it )
                        }
                        answer.auditorSectionsId?.let {
                            auditorSectionObjectId = it
                        }
                        lineItemObject.addProperty("auditor_main_question_id", auditQuestion.id)
                        lineItemObject.addProperty("is_checked", answer.isChecked)
                        lineItemObject.addProperty("notes", answer.notes)
                        lineItemObject.addProperty("sort", auditQuestion.sort)

                            //Need to add section id as well
                        answer.auditorSectionsId?.let {
                            auditorSectionObject.addProperty("id",it.toInt())
                        }

                        lineItemsArray.add(lineItemObject)
                    }
                }
            }

            auditorSectionObject.add("auditorSectionsLineItems", lineItemsArray)
            auditorSectionObjectId?.let {
                auditorSectionObject.addProperty("id", it)
            }
            auditorSectionsArray.add(auditorSectionObject)
        }
    }
    dataObject.add("auditorSections", auditorSectionsArray)
    jsonObject.add("data", dataObject)
    return jsonObject

}




