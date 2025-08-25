package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.database.InspectionEntity
import com.pegdesk.android.database.entities.AttachmentEntity
import com.pegdesk.android.enums.AttachmentLinkedTo
import com.pegdesk.android.removeNulls
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.TAG
import org.json.JSONArray
import org.json.JSONObject
import java.io.Serializable

data class AttachmentsAttributesItem(

    @field:SerializedName("id")
    val id: String = PegDeskApp.getLocalID(),

    @field:SerializedName("photo_urls")
    val photoUrls: PhotoUrls? = null,

    @field:SerializedName("local_image_uri")
    val localImageUri: String?,

    @field:SerializedName("local_image_path")
    val localImagePath: String?
) : Serializable {

    fun toEntity(assignedToId: String, linkedTo: AttachmentLinkedTo): AttachmentEntity {
        when (linkedTo) {
            AttachmentLinkedTo.quote ->
                return AttachmentEntity(
                    id,
                    assignedToId,
                    null,
                    null,
                    null,
                    localImageUri,
                    localImagePath,
                    photoUrls?.toEmbedded(),
                )
            AttachmentLinkedTo.line ->
                return AttachmentEntity(
                    id,
                    null,
                    assignedToId,
                    null,
                    null,
                    localImageUri,
                    localImagePath,
                    photoUrls?.toEmbedded(),
                )
            AttachmentLinkedTo.ticket ->
                return AttachmentEntity(
                    id,
                    null,
                    null,
                    assignedToId,
                    null,
                    localImageUri,
                    localImagePath,
                    photoUrls?.toEmbedded(),
                )
            AttachmentLinkedTo.comment ->
                return AttachmentEntity(
                    id,
                    null,
                    null,
                    null,
                    assignedToId,
                    localImageUri,
                    localImagePath,
                    photoUrls?.toEmbedded())

            AttachmentLinkedTo.notes ->
                return AttachmentEntity(
                    id,
                    null,
                    assignedToId,
                    null,
                    null,
                    localImageUri,
                    localImagePath,
                    photoUrls?.toEmbedded(),
                )

        }

    }

    fun toRequestJson(): JSONObject {
        val string = JsonUtils.toJson(this)
        val jsonObject = JSONObject(string)
        jsonObject.remove("local_image_uri")
        jsonObject.remove("local_image_path")
        val returnObject = jsonObject.removeNulls()
        return returnObject
    }
}

fun AttachmentEntity.fromEntity(): AttachmentsAttributesItem {
    return AttachmentsAttributesItem(
        id,
        photo_urls?.fromEmbedded(),
        local_image_uri,
        local_image_path
    )
}

fun List<AttachmentsAttributesItem>.toRequestJson(): JSONArray {
    val jsonArray = JSONArray()
    this.forEach {
        var photoUrls =it.photoUrls?.small
        if (!it.id.contains("loc_"))
            jsonArray.put(it.toRequestJson())
    }
    return jsonArray
}