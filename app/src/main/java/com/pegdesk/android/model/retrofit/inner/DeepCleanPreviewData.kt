package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName

class DeepCleanPreviewData(
    @SerializedName("id") val id: String,
    @SerializedName("ticket_created_for_inspection") val ticketCreatedForInspection: Boolean,
    @SerializedName("line_item_id") val lineItemId: String?,
    @SerializedName("platform") val platform: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("private") val private: Boolean,
    @SerializedName("subject") val subject: String,
    @SerializedName("message") val message: String,
    @SerializedName("status") val status: String,
    @SerializedName("priority") val priority: String,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("inspection_id") val inspectionId: String?,
    @SerializedName("due_on") val dueOn: String,
    @SerializedName("start_time") val startTime: String,
    @SerializedName("account") val account: AccountPreview,
    @SerializedName("requestor_user") val requestorUser: RequestorUserPreview,
    @SerializedName("attachments_attributes") val attachmentsAttributes: List<AttachmentPreview>,
    @SerializedName("comments_attributes") val commentsAttributes: List<CommentPreview>,
    @SerializedName("category") val category: CategoryPreview,
    @SerializedName("elapsed_days") val elapsedDays: Int,
    @SerializedName("user") val user: UserPreview,
    @SerializedName("ticketEvent") val ticketEvent: TicketEventPreview,
    @SerializedName("updated_on") val updatedOn: String?,
    @SerializedName("app_updated_on") val appUpdatedOn: String?,
    @SerializedName("end_time") val endTime: String
)

data class AccountPreview(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("account_number") val accountNumber: String,
    @SerializedName("address") val address: AddressPreview,
    @SerializedName("timezone") val timezone: String
)

data class AddressPreview(
    @SerializedName("id") val id: String,
    @SerializedName("city") val city: String,
    @SerializedName("state") val state: String,
    @SerializedName("zip") val zip: String,
    @SerializedName("country") val country: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("formatted_address") val formattedAddress: String,
    @SerializedName("timezone") val timezone: String
)

data class RequestorUserPreview(
    @SerializedName("id") val id: String,
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String,
    @SerializedName("photo_urls") val photoUrls: PhotoUrlsPreview
)

data class PhotoUrlsPreview(
    @SerializedName("original") val original: String,
    @SerializedName("medium") val medium: String,
    @SerializedName("small") val small: String
)

data class AttachmentPreview(
    @SerializedName("id") val id: String,
    @SerializedName("photo_urls") val photoUrls: PhotoUrlsPreview
)

data class CommentPreview(
    @SerializedName("id") val id: String,
    @SerializedName("description") val description: String,
    @SerializedName("ticket_id") val ticketId: String,
    @SerializedName("active_status") val activeStatus: Int,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("user_id") val userId: String,
    @SerializedName("user") val user: UserPreview
)


data class CategoryPreview(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("active_status") val activeStatus: String
)

data class UserPreview(
    @SerializedName("id") val id: String,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String,
    @SerializedName("photo_urls") val photoUrls: PhotoUrlsPreview,
    @SerializedName("account_timezone") val accountTimezone: String
)

data class TicketEventPreview(
    @SerializedName("id") val id: Int,
    @SerializedName("schedule_ticket_id") val scheduleTicketId: String,
    @SerializedName("account_id") val accountId: String,
    @SerializedName("start_time") val startTime: String,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("schedule_ticket") val scheduleTicket: ScheduleTicketPreview
)

data class ScheduleTicketPreview(
    @SerializedName("id") val id: String,
    @SerializedName("start_date") val startDate: String,
    @SerializedName("end_date") val endDate: String
)