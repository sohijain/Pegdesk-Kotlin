package com.pegdesk.android.model.pojo

data class FormAccessActions(
    val audit: Audit,
    val building_profiles: BuildingProfilesX,
    val inventory: InventoryX,
    val logbook: LogbookX,
    val projects: ProjectsX,
    val tag: TagX,
    val team_management: TeamManagementX
)