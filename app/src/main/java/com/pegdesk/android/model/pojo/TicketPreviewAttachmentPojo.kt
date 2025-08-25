package com.pegdesk.android.repository.com.pegdesk.android.model.pojo

import android.net.Uri
import com.pegdesk.android.model.retrofit.inner.AttachmentsAttributesItem
import com.pegdesk.android.model.retrofit.inner.Photopath

data class TicketPreviewAttachmentPojo(val uri: Uri?=null,
                                       val attachmentsAttributesItem: AttachmentsAttributesItem?=null,
                                       val attachmentPath: Photopath):java.io.Serializable

