package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.database.entities.InspectionFormEntity
import com.pegdesk.android.database.entities.combined.InspectionFormWithAccountInfo
import com.pegdesk.android.database.entities.combined.InspectionFormWithAllAttributes
import com.pegdesk.android.removeNulls
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.TAG
import org.json.JSONObject

data class InspectionFormItem(

    @field:SerializedName("id")
    var id: String? = null,

    @field:SerializedName("mode")
    var mode: String? = null,

    @field:SerializedName("private")
    var jsonMemberPrivate: Boolean? = null,

    @field:SerializedName("form_category")
    var formCategory: String? = null,

    @field:SerializedName("name")
    val name: String? = null,
    @field:SerializedName("sections_attributes")
    var sectionsAttributes: List<SectionsAttributesItem>? = null,
    @field:SerializedName("line_items_attributes_without_section")
    val lineItemsAttributesWithoutSection: List<LineItemAttribute>? = null,

    @field:SerializedName("accounts")
    val accounts: List<Int>? = null,

    @field:SerializedName("hidden_value")
    var hiddenValue: Boolean? = null,

    @field:SerializedName("hidden_status")
    var hiddenStatus: Boolean? = null,

    @field:SerializedName("category")
    var category: Category? = null,

    @field:SerializedName("created_at")
    val createdAt: String? = null,
    @field:SerializedName("updated_at")
    val updatedAt: String? = null,

    @field:SerializedName("active_status")
    var activeStatus: String? = null,

    @field:SerializedName("criteria_id")
    var criteriaId:String?=null,


) {
    fun toEntity(categoryId:String?): InspectionFormEntity {
        return InspectionFormEntity(id!!, categoryId,mode,jsonMemberPrivate,formCategory,name,hiddenValue,hiddenStatus,createdAt,updatedAt,activeStatus,criteriaId)
    }

    fun updateIdsForAll() {
        val serverId = id
        val localId = "${PegDeskApp.getLocalID()}-${serverId}"
        id = localId

        sectionsAttributes?.forEach { sectionItem->
            sectionItem.id = PegDeskApp.getLocalID()
            sectionItem.inspectionFormId = id
            sectionItem.lineItemsAttributes?.forEach {
                it.id = PegDeskApp.getLocalID()
                it.sectionId = sectionItem.id
            }
        }
    }

    fun merge(inspectionForm: InspectionFormItem?) {
        inspectionForm?.let {
            id = it.id
            mode = mode ?: it.mode
            jsonMemberPrivate = jsonMemberPrivate ?: it.jsonMemberPrivate
            formCategory = formCategory ?: it.formCategory
            hiddenValue = hiddenValue ?: it.hiddenValue
            hiddenStatus =hiddenStatus ?:  it.hiddenStatus
            category = category ?: it.category
            activeStatus =activeStatus ?:  it.activeStatus

            sectionsAttributes?.forEach { sectionAttributeItem ->
               val updatedSection = it.sectionsAttributes?.find { it.name?.equals(sectionAttributeItem.name)  ?: false && it.sort?.equals(sectionAttributeItem.sort) ?: false}
                sectionAttributeItem.merge(updatedSection)
            }

        }
    }

    fun toRequestJson(): JSONObject {
        val string = JsonUtils.toJson(this)
        val jsonObject = JSONObject(string)
        jsonObject.remove("updated_at")
        jsonObject.remove("created_at")

        val sectionsValue = sectionsAttributes
        if (sectionsValue != null) {
            jsonObject.put("sections_attributes", sectionsValue.toRequestJson())
        } else {
            jsonObject.put("sections_attributes", org.json.JSONArray())
        }

        val returnObject = jsonObject.removeNulls()
        return returnObject
    }
}

fun InspectionFormEntity.fromEntity() : InspectionFormItem{
    return InspectionFormItem(this.form_id,this.mode,this.is_private,this.form_category,this.name,null,null,null,this.hidden_value,this.hidden_status,null,this.created_at,this.updated_at,this.active_status,this.criteria_id)
}

fun InspectionFormWithAccountInfo.fromEntity() : InspectionFormItem{
    return InspectionFormItem(this.inspection.form_id,this.inspection.mode,this.inspection.is_private,this.inspection.form_category,this.inspection.name,null,null,null,this.inspection.hidden_value,this.inspection.hidden_status,null,this.inspection.created_at,this.inspection.updated_at,this.inspection.active_status,this.inspection.criteria_id)
}

fun InspectionFormWithAllAttributes.fromEntity() : InspectionFormItem{
    return InspectionFormItem(this.inspection?.form_id,this.inspection?.mode,this.inspection?.is_private,this.inspection?.form_category,this.inspection?.name,sections?.map { it.fromEntity() },null,null,this.inspection?.hidden_value,this.inspection?.hidden_status,this.category?.fromEntity(),this.inspection?.created_at,this.inspection?.updated_at,this.inspection?.active_status,this.inspection?.criteria_id)

}