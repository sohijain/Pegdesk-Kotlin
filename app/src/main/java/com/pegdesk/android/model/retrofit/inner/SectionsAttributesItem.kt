package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.adapters.simple.TAG
import com.pegdesk.android.database.entities.SectionAttributeEntity
import com.pegdesk.android.database.entities.combined.SectionWithLineAttributes
import com.pegdesk.android.model.helpers.SectionLineMerger
import com.pegdesk.android.removeNulls
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import org.json.JSONArray
import org.json.JSONObject

data class SectionsAttributesItem(

    @field:SerializedName("id")
    var id: String? = null,

    @field:SerializedName("inspection_form_id")
    var inspectionFormId: String? = null,

    @field:SerializedName("n_a")
	var nA: Boolean? = null,

    @field:SerializedName("active_status")
	var activeStatus: String? = null,

    @field:SerializedName("updated_at")
	val updatedAt: String? = null,

    @field:SerializedName("name")
	val name: String? = null,

    @field:SerializedName("line_items_attributes")
	var lineItemsAttributes: List<LineItemAttribute>? = null,

    @field:SerializedName("created_at")
	val createdAt: String? = null,

    @field:SerializedName("sort")
	val sort: Int? = null
):SectionLineMerger{
    fun toEntity():SectionAttributeEntity{
        return SectionAttributeEntity(id!!,inspectionFormId,nA,activeStatus,updatedAt,name,createdAt,sort)
    }

    override fun isSection():Boolean {
        return true
    }

    override fun fetchSectionId(): String {
        return id ?: ""
    }

    override fun fetchCalculatedId(): String {
        return "SectionItem_${id}"
    }

    override fun updateNa(checked: Boolean) {
        nA = checked
    }

    override fun isNa(): Boolean {
        return nA ?: false
    }

    fun merge(sectionsAttributesItem: SectionsAttributesItem?) {
        sectionsAttributesItem?.let{
            id = it.id
            inspectionFormId = it.inspectionFormId
            nA = nA ?: it.nA
            activeStatus = activeStatus?:it.activeStatus
            lineItemsAttributes?.forEach { lineAttributeItem ->
                val updatedLine = it.lineItemsAttributes?.find { it.name?.equals(lineAttributeItem.name)  ?: false && it.sort?.equals(lineAttributeItem.sort) ?: false}
                lineAttributeItem.merge(updatedLine)
            }
        }
    }

    override fun equals(other: Any?): Boolean {
        if(other !=null && other is SectionsAttributesItem){
            return other.id.equals(this.id)
        }
        return super.equals(other)
    }

    fun toRequestJson(): JSONObject {
        val string = JsonUtils.toJson(this)
        val jsonObject = JSONObject(string)
        jsonObject.remove("updated_at")
        jsonObject.remove("created_at")
        jsonObject.put("line_items_attributes",lineItemsAttributes?.toRequestJson())
        val returnObject = jsonObject.removeNulls()
        return returnObject
    }
}

fun SectionWithLineAttributes.fromEntity(): SectionsAttributesItem{
    return SectionsAttributesItem(section.id,section.inspection_form_id,section.n_a, section.active_status,section.updated_at,section.name, lineAttributes.map { it.fromEntity() },section.created_at,section.sort)
}

fun List<SectionsAttributesItem>.toRequestJson(): JSONArray {
    val jsonArray = JSONArray()
    this.forEach {
        jsonArray.put(it.toRequestJson())
    }
    return jsonArray
}
