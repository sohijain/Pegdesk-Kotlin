package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.convertDateToTZFormat
import com.pegdesk.android.convertToUtcTzFormat
import com.pegdesk.android.model.response.PhotoUrls
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.*
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.LogBookRestroomSectionWithLineItems
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.LogBookRestroomWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.RequestFormSectionsWithLineItems
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.RequestFormWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.model.response.fromEntityToUserData
import java.util.*
import kotlin.text.Typography.section

data class RequestFormData(
    @SerializedName("id") var id: String? = null,
    @SerializedName("user_id") var userId: String,
    @SerializedName("date") var date: String,
    @SerializedName("completed") var completed: Boolean,
    @SerializedName("request") var request: String,
    @SerializedName("requester") var requester: String,
    @SerializedName("given_to_id") var givenToId: String,
    @SerializedName("notes") var notes: String?,
    @SerializedName("active_status") var activeStatus: String,
    @SerializedName("created_at") var createdAt: String,
    @SerializedName("updated_at") var updatedAt: String,
    @SerializedName("sections") var sections: SectionsViewForm? = null,
    @SerializedName("user") var user: com.pegdesk.android.repository.com.pegdesk.android.model.response.UserData?,
/*
    @SerializedName("requester") var requester: com.pegdesk.android.repository.com.pegdesk.android.model.response.UserData?,
*/
    @SerializedName("given_to") var givenTo: com.pegdesk.android.repository.com.pegdesk.android.model.response.UserData?
) {

    fun toEntity(isSync: Boolean): RequestFormEntity {
        return RequestFormEntity(
            id.toString(), userId, date, completed, request,
            requester, givenToId,notes, activeStatus,
            createdAt,
            updatedAt,
            isSync
        )
    }

    fun individualItemToJsonObject(): JsonObject {
        val itemObject = JsonObject()
        itemObject.addProperty("id", id)
        itemObject.addProperty("user_id", userId)
        itemObject.addProperty("date", date)
        itemObject.addProperty("completed", completed)
        itemObject.addProperty("request", request)
        itemObject.addProperty("requester", requester)
        itemObject.addProperty("given_to_id", givenToId)
        itemObject.addProperty("notes", notes)
        itemObject.addProperty("active_status", activeStatus)
        itemObject.add(
            "sections", sections!!.individualItemToJsonObject()
        ) // Assuming Section has a toJsonObject() function
        return itemObject
    }

}

data class SectionsViewForm(
    @SerializedName("id") var id: String? = null,
    @SerializedName("request_form_id") var requestFormId: String,
    @SerializedName("checked_count") var checkedCount: Int,
    @SerializedName("total_count") var totalCount: Int,
    @SerializedName("active_status") var activeStatus: String,
    @SerializedName("created_at") var createdAt: String,
    @SerializedName("updated_at") var updatedAt: String,
    @SerializedName("lineItems") var lineItems: List<LineItemsForm>? = null
) {
    fun toEntity(isSync: Boolean): RequestFormSectionEntity {
        return RequestFormSectionEntity(
            id.toString(), requestFormId, checkedCount, totalCount, activeStatus,
            createdAt,
            updatedAt,
            isSync
        )
    }

    fun individualItemToJsonObject(): JsonObject {
        val itemObject = JsonObject()
        itemObject.addProperty("id", id)
        itemObject.addProperty("request_form_id", requestFormId)
        itemObject.addProperty("checked_count", checkedCount)
        itemObject.addProperty("total_count", totalCount)
        itemObject.addProperty("active_status", activeStatus)
        val lineItemArray = JsonArray()
        for (lineItem in lineItems!!) {
            val lineObject = JsonObject()
            lineObject.addProperty("id", lineItem.id)
            lineObject.addProperty("request_form_sections_id", lineItem.requestFormSectionsId)
            lineObject.addProperty("name", lineItem.name)
            lineObject.addProperty("checked", lineItem.checked)
            lineObject.addProperty("sort", lineItem.sort)
            lineObject.addProperty("active_status", lineItem.activeStatus)
            lineItemArray.add(lineObject)
        }
        itemObject.add("lineItems", lineItemArray)

        return itemObject
    }
}

data class LineItemsForm(
    @SerializedName("id") var id: String? = null,
    @SerializedName("request_form_sections_id") var requestFormSectionsId: String,
    @SerializedName("name") var name: String,
    @SerializedName("checked") var checked: Boolean,
    @SerializedName("sort") var sort: Int,
    @SerializedName("active_status") var activeStatus: String,
    @SerializedName("created_at") var createdAt: String,
    @SerializedName("updated_at") var updatedAt: String
) {
    fun toEntity(isSync: Boolean): RequestFormLineItemEntity {
        return RequestFormLineItemEntity(
            id.toString(), requestFormSectionsId, name, checked, sort, activeStatus,
            createdAt,
            updatedAt,
            isSync
        )
    }

}

fun RequestFormWithAllAttributes.fromEntity(): RequestFormData {
    return RequestFormData(
        requestFormEntity.id,
        requestFormEntity.user_id ?: "",
        requestFormEntity.date,
        requestFormEntity.completed,
        requestFormEntity.request,
        requestFormEntity.requester,
        requestFormEntity.given_to_id,
        requestFormEntity.notes,
        requestFormEntity.active_status,
        requestFormEntity.created_at,
        requestFormEntity.updated_at,
        section.fromEntity(),
        user?.fromEntityToUserData(), givenTo?.fromEntityToUserData()
    )
}

fun RequestFormSectionsWithLineItems.fromEntity(): SectionsViewForm {
    return SectionsViewForm(
        sectonView.id,
        sectonView.request_form_id,
        sectonView.checked_count,
        sectonView.total_count,
        sectonView.active_status,
        sectonView.created_at,
        sectonView.updated_at,
        lineItems.map { it.fromEntity() })
}

fun RequestFormLineItemEntity.fromEntity(): LineItemsForm {
    return LineItemsForm(
        id,
        request_form_sections_id,
        name,
        checked,
        sort,
        active_status,
        created_at,
        updated_at
    )
}

//createRequestDataClass
data class CreateRequestFormLineItemRequestData(
    val name: String,
    var checked: Boolean,
    val sort: Int
) {
    fun toEntity(request_form_sections_id: String): RequestFormLineItemEntity {
        val localId = PegDeskApp.getLocalID()
        return RequestFormLineItemEntity(
            localId,
            request_form_sections_id,
            name,
            checked,
            sort,
            "active",
            Date().convertToUtcTzFormat(),
            Date().convertToUtcTzFormat(),
            false
        )
    }

}

fun RequestFormLineItemEntity.fromEntityToCreateRequest(): CreateRequestFormLineItemRequestData{
    return CreateRequestFormLineItemRequestData(name,checked,sort)
}


data class CreateRequestFormSectionsRequestData(
    val checked_count: Int,
    val total_count: Int,
    val lineItems: List<CreateRequestFormLineItemRequestData>
) {
    fun individualItemToJsonObject(): JsonObject {
        val itemObject = JsonObject()
        itemObject.addProperty("checked_count", checked_count)
        itemObject.addProperty("total_count", total_count)
        val lineItemArray = JsonArray()
        for (lineItem in lineItems) {
            val lineObject = JsonObject()
            lineObject.addProperty("name", lineItem.name)
            lineObject.addProperty("checked", lineItem.checked)
            lineObject.addProperty("sort", lineItem.sort)
            lineItemArray.add(lineObject)
        }
        itemObject.add("lineItems", lineItemArray)

        return itemObject
    }

    fun toEntity(request_form_id: String): RequestFormSectionEntity {
        val localId = PegDeskApp.getLocalID()
        return RequestFormSectionEntity(
            localId,
            request_form_id,
            checked_count,
            total_count,
            "active",
            Date().convertToUtcTzFormat(), Date().convertToUtcTzFormat(),
            false
        )
    }

}

fun RequestFormSectionsWithLineItems.fromEntityToCreateRequest(): CreateRequestFormSectionsRequestData{
    return CreateRequestFormSectionsRequestData(sectonView.checked_count,sectonView.total_count, lineItems.map { it.fromEntityToCreateRequest() })
}


data class CreateRequestFormRequestData(
    val completed: Boolean,
    val request: String,
    val requester: String?,
    val given_to_id: Int,
    val date: String,
    val notes: String?,
    val sections: CreateRequestFormSectionsRequestData
) {

    fun individualItemToJsonObject(): JsonObject {
        val itemObject = JsonObject()
        itemObject.addProperty("completed", completed)
        itemObject.addProperty("request", request)
        itemObject.addProperty("requester", requester)
        itemObject.addProperty("given_to_id", given_to_id)
        itemObject.addProperty("notes", notes)
        itemObject.addProperty("date", date)
        itemObject.add(
            "sections", sections.individualItemToJsonObject()
        ) // Assuming Section has a toJsonObject() function
        return itemObject
    }

    fun toEntity(userId:String): RequestFormEntity {
        val localId = PegDeskApp.getLocalID()
        return RequestFormEntity(
            localId, userId, date, completed, request, requester ?: "", given_to_id.toString(), notes,"active",
            Date().convertToUtcTzFormat(), Date().convertToUtcTzFormat(), false
        )
    }
}

fun RequestFormWithAllAttributes.fromEntityToCreateRequest(): CreateRequestFormRequestData{
    return CreateRequestFormRequestData(requestFormEntity.completed,requestFormEntity.request,requestFormEntity.requester,requestFormEntity.given_to_id.toInt(),requestFormEntity.date,requestFormEntity.notes,section.fromEntityToCreateRequest())
}


