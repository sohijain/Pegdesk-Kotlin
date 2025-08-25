package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.database.entities.LineAttributeEntity
import com.pegdesk.android.database.entities.combined.LineWithAllAttributes
import com.pegdesk.android.model.helpers.SectionLineMerger
import com.pegdesk.android.removeNulls
import com.pegdesk.android.repository.com.pegdesk.android.model.response.LineItemPhotoPath
import com.pegdesk.android.utils.JsonUtils
import org.json.JSONArray
import org.json.JSONObject

data class LineItemAttribute(

    @field:SerializedName("id")
    var id: String? = null,

    @field:SerializedName("inspection_form_id")
    var inspectionFormId: String? = null,

    @field:SerializedName("section_id")
    var sectionId: String? = null,

    @field:SerializedName("name")
    val name: String? = null,

    @field:SerializedName("description")
    val description: String? = null,

    @field:SerializedName("comment")
    var comment: String? = null,

    @field:SerializedName("weight")
    val weight: Int? = null,

    @field:SerializedName("score")
    val score: String? = null,

    @field:SerializedName("media_url")
    val mediaUrl: String? = null,

    @field:SerializedName("rating_option_id")
    var ratingOptionId: String? = null,

    @field:SerializedName("rating_option_name")
    var ratingOptionName: String? = null,

    @field:SerializedName("rating_option")
    var ratingOption: RatingOptionItem? = null,

    @field:SerializedName("rating_type_id")
    val ratingTypeId: String? = null,

    @field:SerializedName("rating_type")
    val ratingType: RatingTypeItem? = null,

    @field:SerializedName("customer_rep_available")
    var customerRepAvailable: Boolean? = null,

    @field:SerializedName("n_a")
    var nA: Boolean? = null,

    @field:SerializedName("ticket_created_for_inspection")
    var ticketCreatedForInspection: Boolean? = null,

    @field:SerializedName("quote_created_for_inspection")
    var quoteCreatedForInspection: Boolean? = null,

    @field:SerializedName("sort")
    val sort: Int? = null,

    @field:SerializedName("created_at")
    val createdAt: String? = null,

    @field:SerializedName("updated_at")
    val updatedAt: String? = null,

    @field:SerializedName("active_status")
    val activeStatus: String? = null,

    @field:SerializedName("attachments_attributes")
    var  attachmentsAttributes: List<AttachmentsAttributesItem>? = null,

    @field:SerializedName("attachment_paths")
    var attachmentPath: List<LineItemPhotoPath>? = null,
    var isAttachement: Boolean? = null,

    ):SectionLineMerger {


    @Transient
    var isLineItemIsCustomerComment: Boolean = false

    @Transient
    var defaultRatingItem:RatingOptionItem? = null

    fun toEntity(): LineAttributeEntity {
        return LineAttributeEntity(
            id!!,
            inspectionFormId,
            sectionId!!,
            name,
            description,
            comment,
            weight,
            score,
            mediaUrl,
            ratingOptionId,
            ratingOptionName,
            ratingTypeId,
            customerRepAvailable,
            nA,
            ticketCreatedForInspection,
            quoteCreatedForInspection,
            sort,
            createdAt,
            updatedAt,
            activeStatus
        )
    }

    override fun isSection(): Boolean {
        return false
    }

    override fun fetchSectionId(): String {
        return sectionId ?: ""
    }

    override fun fetchCalculatedId(): String {
        return "LineItem_${id}"
    }

    override fun updateNa(checked: Boolean) {
        nA = checked
    }

    override fun isNa(): Boolean {
        return nA ?: false
    }
    fun updateAttachement(isAttachements: Boolean) {
        isAttachement = isAttachements
    }

    fun isAttachement(): Boolean {
        return isAttachement ?: false
    }

    override fun equals(other: Any?): Boolean {
        if (other != null && other is LineItemAttribute) {
            return other.id.equals(this.id)
        }
        return super.equals(other)
    }

    fun merge(updatedLine: LineItemAttribute?) {
        updatedLine?.let {
            id = it.id
            sectionId = it.sectionId
           comment = comment ?: it.comment

            ratingOptionId = ratingOptionId ?: it.ratingOptionId

            ratingOptionName = ratingOptionName ?: it.ratingOptionName

            ratingOption = ratingOption ?: it.ratingOption

            customerRepAvailable = customerRepAvailable ?: it.customerRepAvailable
            nA = nA ?:it.nA

        }
    }

    fun toRequestJson(): JSONObject {
        val string = JsonUtils.toJson(this)
        val jsonObject = JSONObject(string)
        jsonObject.remove("updated_at")
        jsonObject.remove("created_at")

        val attachmentsValue = attachmentsAttributes
        if (attachmentsValue != null) {
            jsonObject.put("attachments_attributes", attachmentsValue.toRequestJson())
        } else {
            jsonObject.put("attachments_attributes", JSONArray())
        }

        val returnObject = jsonObject.removeNulls()
        return returnObject
    }
}

fun  LineWithAllAttributes.fromEntity():LineItemAttribute{
    return LineItemAttribute(lineAttribute.id, lineAttribute.inspection_form_id,lineAttribute.section_id,lineAttribute.name,lineAttribute.description,lineAttribute.comment,lineAttribute.weight, lineAttribute.score, lineAttribute.media_url,lineAttribute.rating_option_id,lineAttribute.rating_option_name,ratingOption?.fromEntity(),lineAttribute.rating_type_id,ratingType?.fromEntity(),lineAttribute.customer_rep_available,lineAttribute.n_a ?: false,lineAttribute.ticket_created_for_inspection,lineAttribute.quote_created_for_inspection,lineAttribute.sort,lineAttribute.created_at,lineAttribute.updated_at,lineAttribute.active_status,attachments?.map { it.fromEntity() },null)
}

fun List<LineItemAttribute>.toRequestJson(): JSONArray {
    val jsonArray = JSONArray()
    this.forEach {
        jsonArray.put(it.toRequestJson())
    }
    return jsonArray
}



