package com.pegdesk.android.model.pojo

data class TeamManagementX(
    val checklist: Checklist,
    val checklist_log: ChecklistLog,
    val checklist_manager: ChecklistManager,
    val checklist_supervisor_summary: ChecklistSupervisorSummary,
    val training_log: TrainingLog
)