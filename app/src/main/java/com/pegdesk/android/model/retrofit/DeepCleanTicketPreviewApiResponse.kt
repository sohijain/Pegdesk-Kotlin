package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.AccountPreview
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.AttachmentPreview
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CategoryPreview
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CommentPreview
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanChartTicketsData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanPreviewData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanTicketPreviewData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.RequestorUserPreview
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TicketEventPreview
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.UserPreview
import com.pegdesk.android.utils.JsonUtils

class DeepCleanTicketPreviewApiResponse (
    @SerializedName("id") val id: String,
    @SerializedName("ticket_created_for_inspection") val ticketCreatedForInspection: Boolean,
    @SerializedName("line_item_id") val lineItemId: String?,
    @SerializedName("platform") val platform: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("private") val private: Boolean,
    @SerializedName("subject") val subject: String,
    @SerializedName("message") val messageTxt: String,
    @SerializedName("status") val status: String,
    @SerializedName("priority") val priority: String,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("inspection_id") val inspectionId: String?,
    @SerializedName("due_on") val dueOn: String,
    @SerializedName("start_time") val startTime: String,
    /*@SerializedName("account") val account: AccountPreview,
    @SerializedName("requestor_user") val requestorUser: RequestorUserPreview,
    @SerializedName("attachments_attributes") val attachmentsAttributes: List<AttachmentPreview>,
    @SerializedName("comments_attributes") val commentsAttributes: List<CommentPreview>,
    @SerializedName("category") val category: CategoryPreview,
    @SerializedName("elapsed_days") val elapsedDays: Int,
    @SerializedName("user") val user: UserPreview,
    @SerializedName("ticketEvent") val ticketEvent: TicketEventPreview,*/
    @SerializedName("updated_on") val updatedOn: String?,
    @SerializedName("app_updated_on") val appUpdatedOn: String?,
    @SerializedName("end_time") val endTime: String
): BaseResponse() {
    fun toItem(): DeepCleanPreviewData {
        val string = JsonUtils.toJson(this)
        return JsonUtils.parseJson(string) as DeepCleanPreviewData
    }
}