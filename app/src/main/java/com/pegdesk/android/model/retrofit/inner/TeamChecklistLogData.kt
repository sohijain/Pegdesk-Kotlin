package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.convertDateToTZFormat
import com.pegdesk.android.convertToUtcTzFormat
import com.pegdesk.android.model.response.Manager
import com.pegdesk.android.model.response.fromEntityToManager
import com.pegdesk.android.model.retrofit.inner.fromEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamCheckListLogEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.LogListDataWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.User
import java.util.Date

data class TeamChecklistLogData(

	@SerializedName("id"            ) var id           : String?     = null,
	@SerializedName("user_id"       ) var userId       : String?  = null,
	@SerializedName("manager_id"    ) var managerId    : String?  = null,
	@SerializedName("tc_issued"     ) var tcIssued     : Int?     = null,
	@SerializedName("tc_returned"   ) var tcReturned   : Int?     = null,
	@SerializedName("returned"      ) var returned     : Double?     = null,
	@SerializedName("active_status" ) var activeStatus : String?  = null,
	@SerializedName("created_at"    ) var createdAt    : String?  = null,
	@SerializedName("updated_at"    ) var updatedAt    : String?  = null,
	@SerializedName("manager"       ) var manager      : Manager? = null,
	@SerializedName("user"          ) var user         : User?    = null

){
	fun toEntity(): TeamCheckListLogEntity {
		return TeamCheckListLogEntity(
			id!!,
			userId,
			managerId,
			tcIssued,
			tcReturned,
			returned,
			activeStatus,
			createdAt ?: Date().convertToUtcTzFormat(),
			updatedAt ?: Date().convertToUtcTzFormat(),
			true
		)
	}


}
/*fun LogListDataWithAllAttributes.fromEntity() : LogListDataWithAllAttributes {
	val list = LogListDataWithAllAttributes(
		id,
		user_id,manager_id,
		tc_issued,
		tc_returned,
		returned,
		active_status,
		created_at,
		updated_at,
		manager?.fromEntity(),
		,null)
	return list
}*/
fun LogListDataWithAllAttributes.fromEntity(): TeamChecklistLogData {
	return TeamChecklistLogData(
		teamCheckListLogEntity.id,
		teamCheckListLogEntity.user_id,teamCheckListLogEntity.manager_id,
		teamCheckListLogEntity.tc_issued,
		teamCheckListLogEntity.tc_returned,
		teamCheckListLogEntity.returned,
		teamCheckListLogEntity.active_status,
		teamCheckListLogEntity.created_at,
		teamCheckListLogEntity.updated_at,
		manager.firstOrNull()?.fromEntityToManager(),null)
}