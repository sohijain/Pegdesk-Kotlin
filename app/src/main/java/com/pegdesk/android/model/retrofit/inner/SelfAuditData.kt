package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import android.util.Log
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.convertToUtcTzFormat
import com.pegdesk.android.model.response.PhotoUrls
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.*
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.SelfAuditListWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.SelfAuditSectionWithLineItems
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.TeamChecklistSectionWithLineItems
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.TeamChecklistWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AccountData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CompanyData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.UserData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.fromEntity
import com.pegdesk.android.repository.com.pegdesk.android.model.response.fromEntityToUserData
import java.util.*

data class SelfAuditData(
    @SerializedName("id") val id: String,
    @SerializedName("user_id") var user_id: String?,
    @SerializedName("last_step") val last_step: String?,
    @SerializedName("info") var info: String?,
    @SerializedName("location") var location: String?,
    @SerializedName("account_id") var account_id: String?,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("customer_id") var customer_id: String?,
    @SerializedName("submitted_by") val submitted_by: UserData?,
    @SerializedName("user") val user: UserData?,
    @SerializedName("account") val account: AccountData?,
    @SerializedName("customer") val customer: CompanyData?,
    @SerializedName("auditorSections") val auditorSections: List<SelfAuditAuditorSections>
) {

    fun toEntity(is_sync: Boolean = true): SelfAuditListEntity {
        return SelfAuditListEntity(
            id,
            user_id,
            last_step,
            info,
            location,
            account_id,
            activeStatus,
            createdAt,
            updatedAt,
            customer_id,
            is_sync
        )
    }

    fun toUpdateGson(): JsonObject {
        val coreMapsData = JsonObject()
        val createSelfAuditJsonObject = JsonObject()
        createSelfAuditJsonObject.addProperty("id", this.id)
        createSelfAuditJsonObject.addProperty("user_id", this.user_id)
        createSelfAuditJsonObject.addProperty("customer_id", this.customer_id)
        createSelfAuditJsonObject.addProperty("info", this.info)
        createSelfAuditJsonObject.addProperty(
            "location",
            this.location
        )
        createSelfAuditJsonObject.addProperty("account_id", this.account_id)
        val auditorSectionsArray = JsonArray()

        this.auditorSections.forEach { section ->
            val auditorSectionsObject = JsonObject()
            if(!section.id.startsWith("loc_")){
                auditorSectionsObject.addProperty("id", section.id)
            }
            auditorSectionsObject.addProperty(
                "auditor_main_table_id",
                section.auditor_main_table_id
            )
            auditorSectionsObject.addProperty("sort", section.sort) // Sort starts from 1

            val auditorSectionsLineItemsArray = JsonArray()

            section.auditorSectionsLineItems?.forEach { lineItem ->
                val auditorSectionsLineItemsObject = JsonObject()
                if (lineItem.id.toIntOrNull() != null)
                    auditorSectionsLineItemsObject.addProperty("id", lineItem.id)
                auditorSectionsLineItemsObject.addProperty("auditor_id", this.id)
                auditorSectionsLineItemsObject.addProperty(
                    "auditor_main_question_id",
                    lineItem.auditor_main_question_id
                )
                auditorSectionsLineItemsObject.addProperty("sort", lineItem.sort)
                auditorSectionsLineItemsObject.addProperty(
                    "is_checked",
                    lineItem.is_checked
                )
                auditorSectionsLineItemsObject.addProperty(
                    "notes",
                    lineItem.notes
                )
                auditorSectionsLineItemsArray.add(auditorSectionsLineItemsObject)
            }

            // Put the auditorSectionsLineItemsArray outside the inner loop
            auditorSectionsObject.add("auditorSectionsLineItems", auditorSectionsLineItemsArray)

            Log.d("auditorData", "auditorSectionsLineItems" + auditorSectionsLineItemsArray)

            auditorSectionsArray.add(auditorSectionsObject)

        }

        createSelfAuditJsonObject.add("auditorSections", auditorSectionsArray)
        coreMapsData.add("data", createSelfAuditJsonObject)
        return coreMapsData
    }

    fun toCreateGson(): JsonObject {
        val coreMapsData = JsonObject()
        val createSelfAuditJsonObject = JsonObject()
        createSelfAuditJsonObject.addProperty("customer_id", this.customer_id)
        createSelfAuditJsonObject.addProperty("info", this.info)
        createSelfAuditJsonObject.addProperty(
            "location",
            this.location
        )
        createSelfAuditJsonObject.addProperty("account_id", this.account_id)
        val auditorSectionsArray = JsonArray()

        this.auditorSections.forEach { section ->
            val auditorSectionsObject = JsonObject()
            auditorSectionsObject.addProperty(
                "auditor_main_table_id",
                section.auditor_main_table_id
            )
            auditorSectionsObject.addProperty("sort", section.sort) // Sort starts from 1

            val auditorSectionsLineItemsArray = JsonArray()

            section.auditorSectionsLineItems?.forEach { lineItem ->
                val auditorSectionsLineItemsObject = JsonObject()
                auditorSectionsLineItemsObject.addProperty(
                    "auditor_main_question_id",
                    lineItem.auditor_main_question_id
                )
                auditorSectionsLineItemsObject.addProperty("sort", lineItem.sort)
                auditorSectionsLineItemsObject.addProperty(
                    "is_checked",
                    lineItem.is_checked
                )
                auditorSectionsLineItemsObject.addProperty(
                    "notes",
                    lineItem.notes
                )
                auditorSectionsLineItemsArray.add(auditorSectionsLineItemsObject)
            }

            // Put the auditorSectionsLineItemsArray outside the inner loop
            auditorSectionsObject.add("auditorSectionsLineItems", auditorSectionsLineItemsArray)

            Log.d("auditorData", "auditorSectionsLineItems" + auditorSectionsLineItemsArray)

            auditorSectionsArray.add(auditorSectionsObject)

        }

        createSelfAuditJsonObject.add("auditorSections", auditorSectionsArray)
        coreMapsData.add("data", createSelfAuditJsonObject)
        return coreMapsData
    }

}

fun SelfAuditListWithAllAttributes.fromEntity(): SelfAuditData {
    return SelfAuditData(selfAuditListEntity.id, selfAuditListEntity.user_id,
        selfAuditListEntity.last_step,
        selfAuditListEntity.info,
        selfAuditListEntity.location,
        selfAuditListEntity.account_id,
        selfAuditListEntity.active_status,
        selfAuditListEntity.created_at,
        selfAuditListEntity.updated_at,
        selfAuditListEntity.customer_id,
        submittedBy?.fromEntityToUserData(),
        user?.fromEntityToUserData(),
        account?.fromEntity(),
        customer?.fromEntity(),
        sections.map { it.fromEntity() })
}



data class SelfAuditAuditorSections(
    @SerializedName("id") val id: String,
    @SerializedName("auditor_id") val auditor_id: String,
    @SerializedName("auditor_main_table_id") val auditor_main_table_id: String,
    @SerializedName("sort") val sort: Int?,
    @SerializedName("active_status") val active_status: String,
    @SerializedName("created_at") val created_at: String,
    @SerializedName("updated_at") val updated_at: String,
    @SerializedName("auditorMainTable") val auditorMainTable: SelfAuditAuditorMainTable?,
    @SerializedName("auditorSectionsLineItems") val auditorSectionsLineItems: List<AuditorSectionsLineItems>?
) {

    fun toEntity(): SelfAuditAuditorSectionsListEntity {
        return SelfAuditAuditorSectionsListEntity(
            id,
            auditor_id,
            auditor_main_table_id,
            sort,
            active_status,
            created_at,
            updated_at
        )
    }

}

fun SelfAuditAuditorSectionsListEntity.fromEntity(): SelfAuditAuditorSections {
    return SelfAuditAuditorSections(
        id,
        auditor_id,
        auditor_main_table_id,
        sort,
        active_status,
        created_at,
        updated_at, null, null
    )
}

fun SelfAuditSectionWithLineItems.fromEntity(): SelfAuditAuditorSections {
    section.let {
        return SelfAuditAuditorSections(it.id,
            it.auditor_id,
            it.auditor_main_table_id,
            it.sort,
            it.active_status,
            it.created_at,
            it.updated_at,
            selftAuditMainTable.fromEntity(),
            lineItems.map { it.fromEntity() })
    }
}

data class SelfAuditAuditorMainTable(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String?,
    @SerializedName("audit_type") val audit_type: String,
    @SerializedName("sort") val sort: Int?,
    @SerializedName("created_at") val created_at: String,
    @SerializedName("updated_at") val updated_at: String,
    @SerializedName("active_status") val active_status: String
) {

    fun toEntity(): SelfAuditAuditorMainTableEntity {
        return SelfAuditAuditorMainTableEntity(
            id,
            title,
            description, audit_type,
            sort,
            active_status,
            created_at,
            updated_at
        )
    }

}

fun SelfAuditAuditorMainTableEntity.fromEntity(): SelfAuditAuditorMainTable {
    return SelfAuditAuditorMainTable(
        id,
        title, description, audit_type,
        sort,
        active_status,
        created_at,
        updated_at
    )
}


data class AuditorSectionsLineItems(
    @SerializedName("id") val id: String,
    @SerializedName("auditor_id") val auditor_id: String?,
    @SerializedName("auditor_sections_id") val auditor_sections_id: String,
    @SerializedName("auditor_main_question_id") val auditor_main_question_id: String,
    @SerializedName("auditor_sections_category_id") val auditor_sections_category_id: String?,
    @SerializedName("sort") val sort: Int?,
    @SerializedName("is_checked") var is_checked: Boolean?,
    @SerializedName("value") val value: Float?,
    @SerializedName("notes") var notes: String?,
    @SerializedName("active_status") val active_status: String,
    @SerializedName("created_at") val created_at: String,
    @SerializedName("updated_at") val updated_at: String,
) {

    fun toEntity(): AuditorSectionsLineItemsEntity {
        return AuditorSectionsLineItemsEntity(
            id,
            auditor_id,
            auditor_sections_id,
            auditor_main_question_id,
            auditor_sections_category_id,
            sort,
            is_checked,
            value,
            notes,
            active_status,
            created_at,
            updated_at
        )

    }
}

fun AuditorSectionsLineItemsEntity.fromEntity(): AuditorSectionsLineItems {
    return AuditorSectionsLineItems(
        id, auditor_id, auditor_sections_id, auditor_main_question_id,
        auditor_sections_category_id,
        sort,
        is_checked,
        value,
        notes,
        active_status,
        created_at,
        updated_at
    )
}

data class CreateSelfAuditData(
    var customer_id: String? = null,
    var info: String? = null,
    var account_id: String? = null,
    var location: String? = null,
) {
    fun toEntity(userId: String): SelfAuditListEntity {
        val localId = PegDeskApp.getLocalID()
        return SelfAuditListEntity(
            localId, userId, null, info!!, location!!, account_id!!, "active",
            Date().convertToUtcTzFormat(), Date().convertToUtcTzFormat(), customer_id!!, false
        )
    }

}

/*data class CreateAuditorSectionsLineItem(
    var auditor_main_question_id: Int? = null,
    var sort: Int? = null,
    var is_checked: String? = null,
    var notes: String? = null
)

data class CreateAuditorSection(
    var auditor_main_table_id: Int? = null,
    var sort: Int? = null,
    var auditorSectionsLineItems: List<CreateAuditorSectionsLineItem>? = null
)*/


