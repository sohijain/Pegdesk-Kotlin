package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.FormAccessActionsEntity

data class FormAccessActions(

	@field:SerializedName("building_profiles")
	val buildingProfiles: BuildingProfilesAccess?,

	@field:SerializedName("projects")
	val projects: ProjectsAccess?,

	@field:SerializedName("logbook")
	val logbook: LogbookAccess?,

	@field:SerializedName("tag")
	val tag: TagAccess?,

	@field:SerializedName("inventory")
	val inventory: InventoryAccess?,

	@field:SerializedName("team_management")
	val teamManagement: TeamManagementAccess?,

	@field:SerializedName("audit")
	val audit: AuditAccess?
){
	fun toEntity(userId:String): FormAccessActionsEntity {
		return FormAccessActionsEntity(
			userId,
			buildingProfiles?.coreMaps?.view ?: false,
			buildingProfiles?.coreMaps?.create ?: false,
			buildingProfiles?.maps?.view ?: false,
			buildingProfiles?.maps?.create ?: false,
			buildingProfiles?.jobCards?.view ?: false,
			buildingProfiles?.jobCards?.create ?: false,
			buildingProfiles?.buildingProfile?.view ?: false,
			buildingProfiles?.buildingProfile?.create ?: false,
			projects?.deepCleanChart?.view ?: false,
			projects?.deepCleanChart?.create ?: false,
			logbook?.porterLog?.view ?: false,
			logbook?.porterLog?.create ?: false,
			tag?.requestFrom?.view ?: false,
			tag?.requestFrom?.create ?: false,
			inventory?.equipmentSafety?.view ?: false,
			inventory?.equipmentSafety?.create ?: false,
			inventory?.monthlyUsageReport?.view ?: false,
			inventory?.monthlyUsageReport?.create ?: false,
			inventory?.dailyKittingSafety?.view ?: false,
			inventory?.dailyKittingSafety?.create ?: false,
			inventory?.bulkStorageSuppliesUsage?.view ?: false,
			inventory?.bulkStorageSuppliesUsage?.create ?: false,
			inventory?.monthlyCostSummary?.view ?: false,
			inventory?.monthlyCostSummary?.create ?: false,
			teamManagement?.checklistManager?.view ?: false,
			teamManagement?.checklistManager?.create ?: false,
			teamManagement?.checklistSupervisorSummary?.view ?: false,
			teamManagement?.checklistSupervisorSummary?.create ?: false,
			teamManagement?.checklistLog?.view ?: false,
			teamManagement?.checklistLog?.create ?: false,
			teamManagement?.trainingLog?.view ?: false,
			teamManagement?.trainingLog?.create ?: false,
			teamManagement?.checklist?.view ?: false,
			teamManagement?.checklist?.create ?: false,
			audit?.selfAudit?.view ?: false,
			audit?.selfAudit?.create ?: false,
			audit?.performanceAudit?.view ?: false,
			audit?.performanceAudit?.create ?: false
		)
	}
}

fun FormAccessActionsEntity.fromEntity(): FormAccessActions{
	val buildingProfiles = BuildingProfilesAccess(CoreMapsAccess(building_profiles_core_map_view, building_profiles_core_map_create), MapsAccess(building_profiles_map_view, building_profiles_map_create),JobCardsAccess(building_profiles_job_card_view,building_profiles_job_card_create), BuildingProfileAccess(building_profiles_building_profile_view,building_profiles_building_profile_create))
	val projects = ProjectsAccess(DeepCleanChartAccess(projects_deep_clean_chart_view,projects_deep_clean_chart_create))
	val logbook = LogbookAccess(PorterLogAccess(log_book_porter_log_view,log_book_porter_log_create))
	val tag = TagAccess(RequestFromAccess(tag_request_from_view,tag_request_from_create))
	val inventory = InventoryAccess(EquipmentSafetyAccess(inventory_equipment_safety_view,inventory_equipment_safety_create), MonthlyUsageReportAccess(inventory_monthly_usage_report_view,inventory_monthly_usage_report_create), DailyKittingSafetyAccess(inventory_daily_kitting_safety_view,inventory_daily_kitting_safety_create),BulkStorageSuppliesUsageAccess(inventory_bulk_storage_supplies_usage_view,inventory_bulk_storage_supplies_usage_create),MonthlyCostSummaryAccess(inventory_monthly_cost_summary_view,inventory_monthly_usage_report_create))
	val teamManagement = TeamManagementAccess(ChecklistManagerAccess(team_management_checklist_manager_view,team_management_checklist_manager_create),ChecklistSupervisorSummaryAccess(team_management_checklist_supervisor_summary_view,team_management_checklist_supervisor_summary_create),ChecklistLogAccess(team_management_checklist_log_view, team_management_checklist_log_create),TrainingLogAccess(team_management_training_log_view,team_management_training_log_create),ChecklistAccess(team_management_checklist_view,team_management_checklist_create))
	val audit = AuditAccess((SelfAuditAccess(audit_self_audit_view,audit_self_audit_create)),PerformanceAuditAccess(audit_performance_audit_view,audit_performance_audit_create))
	return FormAccessActions(buildingProfiles,projects,logbook,tag,inventory,teamManagement,audit)
}

data class BulkStorageSuppliesUsageAccess(

	@field:SerializedName("view")
	val view: Boolean?,

	@field:SerializedName("create")
	val create: Boolean?
)

data class InventoryAccess(

	@field:SerializedName("equipment_safety")
	val equipmentSafety: EquipmentSafetyAccess?,

	@field:SerializedName("monthly_usage_report")
	val monthlyUsageReport: MonthlyUsageReportAccess? ,

	@field:SerializedName("daily_kitting_safety")
	val dailyKittingSafety: DailyKittingSafetyAccess? ,

	@field:SerializedName("bulk_storage_supplies_usage")
	val bulkStorageSuppliesUsage: BulkStorageSuppliesUsageAccess? ,

	@field:SerializedName("monthly_cost_summary")
	val monthlyCostSummary: MonthlyCostSummaryAccess?
)

data class ChecklistLogAccess(

	@field:SerializedName("view")
	val view: Boolean? ,

	@field:SerializedName("create")
	val create: Boolean?
)

data class CoreMapsAccess(

	@field:SerializedName("view")
	val view: Boolean? ,

	@field:SerializedName("create")
	val create: Boolean?
)

data class ProjectsAccess(

	@field:SerializedName("deep_clean_chart")
	val deepCleanChart: DeepCleanChartAccess?
)

data class TagAccess(

	@field:SerializedName("request_form")
	val requestFrom: RequestFromAccess?
)
data class AuditAccess(
	@field:SerializedName("self_audit")
	val selfAudit: SelfAuditAccess?,

	@field:SerializedName("performance_audit")
	val performanceAudit: PerformanceAuditAccess?
)

data class SelfAuditAccess(

	@field:SerializedName("view")
	val view: Boolean? ,

	@field:SerializedName("create")
	val create: Boolean?
)

data class PerformanceAuditAccess(

	@field:SerializedName("view")
	val view: Boolean? ,

	@field:SerializedName("create")
	val create: Boolean?
)

data class PorterLogAccess(

	@field:SerializedName("view")
	val view: Boolean? ,

	@field:SerializedName("create")
	val create: Boolean?
)

data class MonthlyCostSummaryAccess(

	@field:SerializedName("view")
	val view: Boolean? ,

	@field:SerializedName("create")
	val create: Boolean?
)

data class TeamManagementAccess(

	@field:SerializedName("checklist_manager")
	val checklistManager: ChecklistManagerAccess? ,

	@field:SerializedName("checklist_supervisor_summary")
	val checklistSupervisorSummary: ChecklistSupervisorSummaryAccess? ,

	@field:SerializedName("checklist_log")
	val checklistLog: ChecklistLogAccess? ,

	@field:SerializedName("training_log")
	val trainingLog: TrainingLogAccess? ,

	@field:SerializedName("checklist")
	val checklist: ChecklistAccess?
)

data class EquipmentSafetyAccess(

	@field:SerializedName("view")
	val view: Boolean? ,

	@field:SerializedName("create")
	val create: Boolean?
)

data class MonthlyUsageReportAccess(

	@field:SerializedName("view")
	val view: Boolean? ,

	@field:SerializedName("create")
	val create: Boolean?
)

data class JobCardsAccess(

	@field:SerializedName("view")
	val view: Boolean? ,

	@field:SerializedName("create")
	val create: Boolean?
)

data class RequestFromAccess(

	@field:SerializedName("view")
	val view: Boolean? ,

	@field:SerializedName("create")
	val create: Boolean?
)

data class ChecklistManagerAccess(

	@field:SerializedName("view")
	val view: Boolean? ,

	@field:SerializedName("create")
	val create: Boolean?
)

data class DeepCleanChartAccess(

	@field:SerializedName("view")
	val view: Boolean? ,

	@field:SerializedName("create")
	val create: Boolean?
)

data class LogbookAccess(

	@field:SerializedName("porter_log")
	val porterLog: PorterLogAccess?
)

data class DailyKittingSafetyAccess(

	@field:SerializedName("view")
	val view: Boolean? ,

	@field:SerializedName("create")
	val create: Boolean?
)

data class TrainingLogAccess(

	@field:SerializedName("view")
	val view: Boolean? ,

	@field:SerializedName("create")
	val create: Boolean?
)

data class MapsAccess(

	@field:SerializedName("view")
	val view: Boolean? ,

	@field:SerializedName("create")
	val create: Boolean?
)

data class BuildingProfileAccess(

	@field:SerializedName("view")
	val view: Boolean? ,

	@field:SerializedName("create")
	val create: Boolean?
)

data class ChecklistAccess(

	@field:SerializedName("view")
	val view: Boolean? ,

	@field:SerializedName("create")
	val create: Boolean?
)

data class BuildingProfilesAccess(

	@field:SerializedName("core_maps")
	val coreMaps: CoreMapsAccess? ,

	@field:SerializedName("maps")
	val maps: MapsAccess? ,

	@field:SerializedName("job_cards")
	val jobCards: JobCardsAccess? ,

	@field:SerializedName("building_profile")
	val buildingProfile: BuildingProfileAccess?
)

data class ChecklistSupervisorSummaryAccess(

	@field:SerializedName("view")
	val view: Boolean? ,

	@field:SerializedName("create")
	val create: Boolean?
)
