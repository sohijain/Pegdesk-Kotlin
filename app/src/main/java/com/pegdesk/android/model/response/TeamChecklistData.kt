package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.Employee
import com.pegdesk.android.model.response.PhotoUrls
import com.pegdesk.android.model.response.User
import com.pegdesk.android.model.response.Users
import com.pegdesk.android.views.formsFlow.EditTeamChecklistActivity

data class TeamChecklistData(
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("user_id")
    var user_id: String? = null,
    @SerializedName("account_id")
    var account_id: String? = null,
    @SerializedName("employee_id")
    var employee_id: String? = null,
    @SerializedName("conducted_by")
    var conducted_by: String? = null,
    @SerializedName("date")
    var date: String? = null,
    @SerializedName("specialist")
    var specialist: String? = null,
    @SerializedName("comments")
    var comments: String? = null,
    @SerializedName("score")
    var score: String? = null,
    @SerializedName("score_of")
    var score_of: String? = null,
    @SerializedName("percentage")
    var percentage: String? = null,
    @SerializedName("goal")
    var goal: String? = null,
    @SerializedName("location")
    var location: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null,
    @SerializedName("created_at")
    var created_at: String? = null,
    @SerializedName("updated_at")
    var updated_at: String? = null,
    @SerializedName("employee_name")
    var employee_name: String? = null,
    @SerializedName("is_pegdesk_user")
    var is_pegdesk_user: String? = null,
    @SerializedName("employee")
    var employee: String? = null,
    @SerializedName("user")
    var user: Users,
    @SerializedName("conductedBy")
    var conductedBy: ConductedBy,
    @SerializedName("sections")
    var sections: List<Section>
)

data class ConductedBy(
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("first_name")
    var first_name: String? = null,
    @SerializedName("last_name")
    var last_name: String? = null,
    @SerializedName("email")
    var email: String? = null,
    @SerializedName("photo_urls")
    var photo_urls: PhotoUrls
)

data class Section(
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("team_checklist_id")
    var team_checklist_id: String? = null,
    @SerializedName("name")
    var name: String? = null,
    @SerializedName("checked_count")
    var checked_count: String? = null,
    @SerializedName("total_count")
    var total_count: String? = null,
    @SerializedName("sort")
    var sort: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null,
    @SerializedName("created_at")
    var created_at: String? = null,
    @SerializedName("updated_at")
    var updated_at: String? = null,
    @SerializedName("lineItems")
    var lineItems: List<LineItemss>

)

data class LineItemss(
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("team_checklist_section_id")
    var team_checklist_section_id: String? = null,
    @SerializedName("name")
    var name: String? = null,
    @SerializedName("is_checked")
    var is_checked: String? = null,
    @SerializedName("sort")
    var sort: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null,
    @SerializedName("created_at")
    var created_at: String? = null,
    @SerializedName("updated_at")
    var updated_at: String? = null
)