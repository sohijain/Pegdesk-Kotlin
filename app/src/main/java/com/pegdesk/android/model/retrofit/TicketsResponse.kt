package com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.response.*
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.repository.com.pegdesk.android.model.response.StatusLog
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.ScheduleTicketItem

data class TicketsResponse(

	@field:SerializedName("ticket_no_of_rows")
	val ticketNoOfRows: String? = null,

	@field:SerializedName("count")
	val count :String ?=null,

	@field:SerializedName("tickets")
	val tickets: List<TicketItem>? = null,

	@field:SerializedName("scheduleTickets")
	var scheduleTickets : List<ScheduleTicketItem>? =null,
	@field:SerializedName("user_ticket_no_of_rows")
	val userTicketNoOfRows: String? = null,

	@field:SerializedName("dahboard_count")
	val dahboardCount: String? = null,


	@field:SerializedName("ticket_page_count")
	val ticketPageCount: Int? = null,

	@field:SerializedName("tickets_tol_count")
	val ticketsTolCount: Int? = null,

	@field:SerializedName("total_no_of_pages")
	val totalNoOfPages: Int? = null,

	@field:SerializedName("ticketIds")
	val ticketIds: List<String?>? = null,
	@field:SerializedName("total_open_count")
	val totalOpenCount:String?=null,
	@field:SerializedName("total_accepted_count")
	val totalAcceptedCount:String?=null,
	@field:SerializedName("total_resolved_count")
	val totalResolvedCount:String?=null,


	@SerializedName("id"            ) var id           : Int?                 = null,
	@SerializedName("is_emergency"  ) var isEmergency  : Boolean?             = null,
	@SerializedName("delivery_at"   ) var deliveryAt   : String?              = null,
	@SerializedName("status"        ) var status       : String?              = null,
	@SerializedName("account_id"    ) var accountId    : String?              = null,
	@SerializedName("creator_id"    ) var creatorId    : String?              = null,
	@SerializedName("manager_id"    ) var managerId    : String?              = null,
	@SerializedName("approver_id"   ) var approverId   : String?              = null,
	@SerializedName("supervisor_id" ) var supervisorId : String?              = null,
	@SerializedName("active_status" ) var activeStatus : String?              = null,
	@SerializedName("created_at"    ) var createdAt    : String?              = null,
	@SerializedName("updated_at"    ) var updatedAt    : String?              = null,
	@SerializedName("creator"       ) var creator      : Creator?=null,
	@SerializedName("manager"       ) var manager      : Manager?=null,
	@SerializedName("approver"      ) var approver     : Approver?=null,
	@SerializedName("supervisor"    ) var supervisor   : Supervisor?=null,
	@SerializedName("status_log"    ) var statusLog    : ArrayList<StatusLog> = arrayListOf(),
	@SerializedName("account"       ) var account      : Account?             = Account(),
	@SerializedName("items"         ) var items        : ArrayList<Items>     = arrayListOf()


) : BaseResponse()