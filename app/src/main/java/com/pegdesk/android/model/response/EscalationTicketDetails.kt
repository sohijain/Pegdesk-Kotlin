package com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.Category
import com.pegdesk.android.model.retrofit.inner.Photopath
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.utils.JsonUtils

data class EscalationTicketDetails(
    @SerializedName("id"                            ) var id                         : String?                       = null,
    @SerializedName("ticket_created_for_inspection" ) var ticketCreatedForInspection : Boolean?                      = null,
    @SerializedName("line_item_id"                  ) var lineItemId                 : String?                       = null,
    @SerializedName("platform"                      ) var platform                   : String?                       = null,
    @SerializedName("created_at"                    ) var createdAt                  : String?                       = null,
    @SerializedName("updated_at"                    ) var updatedAt                  : String?                       = null,
    @SerializedName("app_updated_at"                ) var appUpdatedAt               : String?                       = null,
    @SerializedName("app_created_at"                ) var appCreatedAt               : String?                       = null,
    @SerializedName("private"                       ) var private                    : Boolean?                      = null,
    @SerializedName("subject"                       ) var subject                    : String?                       = null,
    @SerializedName("status"                        ) var status                     : String?                       = null,
    @SerializedName("priority"                      ) var priority                   : String?                       = null,
    @SerializedName("active_status"                 ) var activeStatus               : String?                       = null,
    @SerializedName("inspection_id"                 ) var inspectionId               : String?                       = null,
    @SerializedName("due_on"                        ) var dueOn                      : String?                       = null,
    @SerializedName("start_time"                    ) var startTime                  : String?                       = null,
    @SerializedName("account"                       ) var account                    : Account?                      = Account(),
    @SerializedName("attachments_attributes"        ) var attachmentsAttributes      : ArrayList<String>             = arrayListOf(),
    @SerializedName("comments_attributes"           ) var commentsAttributes         : ArrayList<CommentsAttributes> = arrayListOf(),
    @SerializedName("category"                      ) var category                   : Category                          = Category(),
    @SerializedName("elapsed_days"                  ) var elapsedDays                : Int?                          = null,
    @SerializedName("user"                          ) var user                       : ArrayList<User>?                  = arrayListOf(),
    @SerializedName("pegassure_feedback"            ) var pegassureFeedback          : PegassureFeedback?            = PegassureFeedback(),
    var categoryItem: Category? = null,
    @field:SerializedName("category_id")
    var categoryId: String? = null
):BaseResponse() {
    fun toTicketItem():TicketItem {
        val string = JsonUtils.toJson(this)
        return JsonUtils.parseJson(string) as TicketItem
    }
}


