package com.pegdesk.android.model.pojo

data class FormAccess(
    val building_profiles: BuildingProfiles,
    val inventory: Inventory,
    val logbook: Logbook,
    val projects: Projects,
    val tag: Tag,
    val team_management: TeamManagement
)