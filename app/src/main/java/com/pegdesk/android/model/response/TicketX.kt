package com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ReturnNewItems

data class InventoryTicketDetails(
    val account: AccountX,
    val account_id: String,
    val active_status: String,
    val approver: Approver,
    val approver_id: String,
    val created_at: String,
    val creator: Creator,
    val creator_id: String,
    val delivery_at: Any,
    val id: Int,
    val is_emergency: Boolean,
    val items: List<Items>,
    val manager: Manager,
    val manager_id: String,
    val status: String,
    val supervisor: Supervisor,
    val supervisor_id: String,
    val updated_at: String,
    @field:SerializedName("returnItems")
    var returnItems:kotlin.collections.ArrayList<ReturnedItems>?=null,
    @field:SerializedName("returnNewItems")
    var returnNewItem: kotlin.collections.ArrayList<ReturnNewItems>?=null,
):BaseResponse()