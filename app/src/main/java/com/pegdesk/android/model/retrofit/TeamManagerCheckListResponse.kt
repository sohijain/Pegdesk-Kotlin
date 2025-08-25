package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.response.PhotoUrls
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamManagerChecklistData
import com.pegdesk.android.utils.JsonUtils
import java.util.Date

data class TeamManagerCheckListResponse(
    @SerializedName("total"        ) var total        : String?         = null,
    @SerializedName("totalPages"   ) var totalPages   : Int?            = null,
    @SerializedName("currentCount" ) var currentCount : Int?            = null,
    @SerializedName("currentPage"  ) var currentPage  : Int?            = null,
    @SerializedName("limit"        ) var limit        : Int?            = null,
    @SerializedName("data") var data: ArrayList<TeamManagerChecklistData> = arrayListOf()

):BaseResponse() {
    fun toItem(): TeamCheckListManagerArrayListData {
        val string = JsonUtils.toJson(this)
        return JsonUtils.parseJson(string) as TeamCheckListManagerArrayListData
    }
}

class TeamCheckListManagerArrayListData{
    @SerializedName("id") var id: String?=null
    @SerializedName("customer_id") var customer_id: String?=null
    @SerializedName("customer_name") var customer_name: String?=null
    @SerializedName("manager_id") var manager_id: String?=null
    @SerializedName("manager_name") var manager_name: String?=null
    @SerializedName("month") var month: String?=null
    @SerializedName("year") var year: String?=null
    @SerializedName("supervisor_name") var supervisor_name: String?=null
    @SerializedName("supervisor_id") var supervisor_id: String?=null
    @SerializedName("job_name") var job_name: String?=null
    @SerializedName("job_id") var job_id: String?=null
    @SerializedName("cleaning_workers") var cleaning_workers: Int?=null
    @SerializedName("tc_completed") var tc_completed: Int?=null
    @SerializedName("completed_percentage") var completed_percentage: Double?=null
    @SerializedName("is_Sync") var is_Sync: Boolean?=null
    @SerializedName("created_at") var created_at: Date?=null
    @SerializedName("updated_at") var updated_at: Date?=null
    @SerializedName("timezone") var timezone: String?=null
}



//data class ManagerEntity(
//    val id: String,
//    val first_name: String,
//    val last_name: String,
//    val email: String,
//    val photo_urls: PhotoUrls
//)
//
//data class CompanyEntity(
//    val id: String,
//    val name: String,
//    val company_number: String
//)
//
//data class UserEntity(
//    val id: String,
//    val first_name: String,
//    val last_name: String,
//    val email: String,
//    val photo_urls: Map<String, String>
//)
//
//data class SectionsEntity(
//    val id: Int,
//    val team_checklist_manager_summary_id: String,
//    val supervisor_id: String,
//    val cleaning_workers: Int,
//    val team_checklist_completed: Int,
//    val completed: Double,
//    val account_id: String,
//    val active_status: String,
//    val created_at: String,
//    val updated_at: String,
//    val supervisor: SupervisorEntity,
//    val account: AccountEntity
//)
//
//data class SupervisorEntity(
//    val id: String,
//    val first_name: String,
//    val last_name: String,
//    val email: String,
//    val photo_urls: Map<String, String>
//)
//
//data class AccountEntity(
//    val id: String,
//    val active_status: String,
//    val account_number: String,
//    val timezone: String,
//    val name: String
//)

