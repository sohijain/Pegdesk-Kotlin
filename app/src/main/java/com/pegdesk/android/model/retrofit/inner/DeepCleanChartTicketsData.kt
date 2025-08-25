package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import java.io.Serializable

class DeepCleanChartTicketsData(
    @SerializedName("id") var id: String,
    @SerializedName("region_id") var region_id: String,
    @SerializedName("subject") var subject: String,
    @SerializedName("message") var message: String,
    @SerializedName("priority") var priority: String,
    @SerializedName("due_on") var due_on: String,
    @SerializedName("title") var title: String,
    @SerializedName("start_time") var start_date: String,
    @SerializedName("end_date") var end_date: String,
    @SerializedName("account_id") var account_id: String,
    @SerializedName("created_by") var created_by: CreatedByDeepCleanTicket,
    @SerializedName("assigned_to") var assigned_to: String,
    @SerializedName("category_id") var categoryId: String,
    @SerializedName("timezone_config_id") var timezone_config_id: String,
    @SerializedName("active_status") var active_status: String,
    @SerializedName("created_at") var created_at: String,
    @SerializedName("updated_at") var updated_at: String,
    @SerializedName("elapsed_days") var elapsed_days: Int,
    @SerializedName("emails_sent_to_count") var emails_sent_to_count: Int,
    @SerializedName("account") var account: AccountDeepCleanTicket,
    @SerializedName("category") var category: CategoryDeepCleanTicket,
    @SerializedName("comments_attributes") var comments_attributes: ArrayList<CommentsAttributesDeepCleanTicket>,
    @SerializedName("user") var user: UserDeepCleanTicket,
    @SerializedName("requestor_user") var requestor_user: RequestorDeepCleanTicket,
    @SerializedName("inspection_id") var inspection_id: Int,
    @SerializedName("private") var private: Boolean,
    @SerializedName("status") var status: String,
    @SerializedName("ticketEvent") var ticketEvent: TicketEventsDeepCleanTicket,
    @SerializedName("attachments_attributes") val attachmentsAttributes : ArrayList<AttachmentsAttributesCommentsDeepCleanTicket>,
) : Serializable

data class CreatedByDeepCleanTicket(
    @SerializedName("id") val id : String,
    @SerializedName("first_name") val first_name : String,
    @SerializedName("last_name") val last_name : String,
    @SerializedName("email") val email : String,
    @SerializedName("account_timezone") val account_timezone : String,
) : Serializable

data class AccountDeepCleanTicket(
    @SerializedName("id") val id : String,
    @SerializedName("name") val name : String,
    @SerializedName("timezone") val timezone : String,
    @SerializedName("company_associated") val company_associated : String,
    @SerializedName("generic_url") val generic_url : String,
    @SerializedName("account_number") val account_number : String,
    @SerializedName("address") val address : AddressDeepCleanTickets,
)

data class AddressDeepCleanTickets(
    @SerializedName("id") val id : Int,
    @SerializedName("address") val address : String,
    @SerializedName("city") val city : String,
    @SerializedName("state") val state : String,
    @SerializedName("zip") val zip : String,
    @SerializedName("country") val country : String,
    @SerializedName("latitude") val latitude : Double,
    @SerializedName("longitude") val longitude : Double,
    @SerializedName("formatted_address") val formatted_address : String,
    @SerializedName("timezone") val timezone : String,
    @SerializedName("created_at") val created_at : String,
    @SerializedName("updated_at") val updated_at : String,
)

data class CategoryDeepCleanTicket(
    @SerializedName("id") val id : String,
    @SerializedName("name") val name : String,
    @SerializedName("active_status") val active_status : String,
    @SerializedName("created_at") val created_at : String,
    @SerializedName("updated_at") val updated_at : String,
    @SerializedName("hide") val hide : Boolean,
)

data class CommentsAttributesDeepCleanTicket(
    @SerializedName("id") val id : String,
    @SerializedName("description") val description : String,
    @SerializedName("ticket_id") val ticket_id : String,
    @SerializedName("active_status") val active_status : Int,
    @SerializedName("created_at") val created_at : String,
    @SerializedName("updated_at") val updated_at : String,
    @SerializedName("user_id") val user_id : String,
    @SerializedName("attachments") val attachments : ArrayList<AttachmentsCommentsDeepCleenTicket>,
    @SerializedName("user") val user : UserDeepCleanTicket,
)

data class AttachmentsCommentsDeepCleenTicket(
    @SerializedName("id") val id : String,
    @SerializedName("category") val category : Int,
    @SerializedName("entity_type") val entity_type : String,
    @SerializedName("entity_id") val entity_id : String,
    @SerializedName("photo_path") val photo_path : String,
    @SerializedName("active_status") val active_status : String,
    @SerializedName("created_at") val created_at : String,
    @SerializedName("updated_at") val updated_at : String,
)

data class AttachmentsAttributesCommentsDeepCleanTicket(
    @SerializedName("id") val id : String,
    @SerializedName("photo_urls") val photo_urls : PhotoUrlsDeepCleanTickets,
)

data class UserDeepCleanTicket(
    @SerializedName("id") val id : Int,
    @SerializedName("first_name") val first_name : String,
    @SerializedName("last_name") val last_name : String,
    @SerializedName("photo_urls") val photo_urls : PhotoUrlsDeepCleanTickets,
    @SerializedName("account_timezone") val account_timezone : String,
)

data class RequestorDeepCleanTicket(
    @SerializedName("id") val id : Int,
    @SerializedName("first_name") val first_name : String,
    @SerializedName("last_name") val last_name : String,
    @SerializedName("photo_urls") val photo_urls : PhotoUrlsDeepCleanTickets,
    @SerializedName("account_timezone") val account_timezone : String,
)

data class TicketEventsDeepCleanTicket(
    @SerializedName("id") val id : Int,
    @SerializedName("schedule_ticket_id") val schedule_ticket_id : String,
    @SerializedName("account_id") val account_id : String,
    @SerializedName("start_time") val start_time : String,
    @SerializedName("active_status") val active_status : String,
    @SerializedName("created_at") val created_at : String,
    @SerializedName("updated_at") val updated_at : String,
    @SerializedName("schedule_ticket") val schedule_ticket : ScheduleTicket_EventsDeepCleanTicket,
)

data class ScheduleTicket_EventsDeepCleanTicket(
    @SerializedName("id") val id : Int,
    @SerializedName("start_date") val start_date : String,
    @SerializedName("end_date") val end_date : String,
    @SerializedName("manager_id") val manager_id : String,
    @SerializedName("building") val building : String,
    @SerializedName("area") val area : String,
    @SerializedName("manager") val manager : Manager_EventsDeepCleanTicket,
)

data class Manager_EventsDeepCleanTicket(
    @SerializedName("id") val id : String,
    @SerializedName("first_name") val first_name : String,
    @SerializedName("last_name") val last_name : String,
    @SerializedName("email") val email : String,
    @SerializedName("account_timezone") val account_timezone : String,
)

data class PhotoUrlsDeepCleanTickets(
    @SerializedName("original") val original : String,
    @SerializedName("medium") val medium : String,
    @SerializedName("small") val small : String,
)