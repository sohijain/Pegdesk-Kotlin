package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class FormAccessActionsEntity(
    @PrimaryKey
    val id:String,

    val building_profiles_core_map_view :Boolean,
    val building_profiles_core_map_create :Boolean,
    val building_profiles_map_view :Boolean,
    val building_profiles_map_create :Boolean,
    val building_profiles_job_card_view :Boolean,
    val building_profiles_job_card_create :Boolean,
    val building_profiles_building_profile_view :Boolean,
    val building_profiles_building_profile_create :Boolean,

    val projects_deep_clean_chart_view :Boolean,
    val projects_deep_clean_chart_create :Boolean,

    val log_book_porter_log_view :Boolean,
    val log_book_porter_log_create :Boolean,

    val tag_request_from_view :Boolean,
    val tag_request_from_create :Boolean,

    val inventory_equipment_safety_view : Boolean,
    val inventory_equipment_safety_create : Boolean,
    val inventory_monthly_usage_report_view  : Boolean,
    val inventory_monthly_usage_report_create : Boolean,
    val inventory_daily_kitting_safety_view  : Boolean,
    val inventory_daily_kitting_safety_create : Boolean,
    val inventory_bulk_storage_supplies_usage_view  : Boolean,
    val inventory_bulk_storage_supplies_usage_create : Boolean,
    val inventory_monthly_cost_summary_view  : Boolean,
    val inventory_monthly_cost_summary_create : Boolean,

    val team_management_checklist_manager_view :Boolean,
    val team_management_checklist_manager_create :Boolean,
    val team_management_checklist_supervisor_summary_view  :Boolean,
    val team_management_checklist_supervisor_summary_create :Boolean,
    val team_management_checklist_log_view  :Boolean,
    val team_management_checklist_log_create :Boolean,
    val team_management_training_log_view  :Boolean,
    val team_management_training_log_create :Boolean,
    val team_management_checklist_view  :Boolean,
    val team_management_checklist_create :Boolean,

    val audit_self_audit_view  :Boolean,
    val audit_self_audit_create  :Boolean,
    val audit_performance_audit_view  :Boolean,
    val audit_performance_audit_create  :Boolean,

    )
