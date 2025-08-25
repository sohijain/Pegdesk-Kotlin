package com.pegdesk.android.model.pojo

import android.net.Uri
import android.os.Parcelable
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.database.entities.AttachmentEntity
import com.pegdesk.android.enums.AttachmentLinkedTo
import com.pegdesk.android.model.retrofit.inner.AttachmentsAttributesItem
import kotlinx.android.parcel.Parcelize

@Parcelize

data class UriAttachemntPojoOffline (val uri: Uri?,
val attachmentsAttributesItem: AttachmentsAttributesItem?,
var path: String?,
) : Parcelable {

    fun toEntity(assignedToId: String, linkedTo: AttachmentLinkedTo): AttachmentEntity {
        when (linkedTo) {
            AttachmentLinkedTo.quote ->
                return AttachmentEntity(
                    PegDeskApp.getLocalID(),
                    assignedToId,
                    null,
                    null,
                    null,
                    uri.toString(),
                    path,
                    null
                )
            AttachmentLinkedTo.line ->
                return AttachmentEntity(
                    PegDeskApp.getLocalID(),
                    null,
                    assignedToId,
                    null,
                    null,
                    uri.toString(),
                    path,
                    null
                )
            AttachmentLinkedTo.ticket ->
                return AttachmentEntity(
                    PegDeskApp.getLocalID(),
                    null,
                    null,
                    assignedToId,
                    null,
                    uri.toString(),
                    path,
                    null
                )
            AttachmentLinkedTo.comment ->
                return AttachmentEntity(
                    PegDeskApp.getLocalID(),
                    null,
                    null,
                    null,
                    assignedToId,
                    uri.toString(),
                    path,
                    null
                )

            AttachmentLinkedTo.notes ->
                return AttachmentEntity(
                    PegDeskApp.getLocalID(),
                    null,
                    assignedToId,
                    null,
                    null,
                    uri.toString(),
                    path,
                    null
                )
        }
    }
}
