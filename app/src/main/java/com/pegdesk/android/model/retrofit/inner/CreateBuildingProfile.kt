package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.PhotoUrls

data class BuildingData(
    val building_name: String?,
    val address: String?,
    val city: String?,
    val account_id: String?,
    val state: String?,
    val zip: String?,
    val sections: List<BuildingSection>?,
    val lineItems: Map<String, Any>?,
    val surveyItems: SurveyItems?
)

data class BuildingSection(
    val area_name: String?,
    val sectionLineItems: List<SectionLineItem>?,
    val total: Int?,
    val comments: String?
)

data class SectionLineItem(
    val column_name: String?,
    val column_value: Int?,
    val sort: Int?
)
data class LineItems(
    val total_sq_footage: Int?,
    val no_of_floors: Int?,
    val common_area_sq_footage: Float?,
    val no_of_restrooms: Int?,
    val clean_tenant_sq_footage: Float?,
    val no_of_fixtures_in_rr: Int?,
    val no_of_stairwells: Int?,
    val no_of_toilets: Int?,
    val stair_width: Float?,
    val stair_length: Float?,
    val no_of_urinals: Int?,
    val stair_sqft: Float?,
    val no_of_sinks: Int?,
    val fte: Int?,
    val no_of_fountains: Int?,
    val elevator_sq_footage: Float?,
    val no_of_elevators: Int?,
    val type_of_floor: String?,
    val primary_carpet_type: String?,
    val carpet_manufacturer: String?,
    val cut_pile_over_pad: String?,
    val glue_down: String?,
    val plush: String?,
    val carpet_tile: String?,
    val others: String?,
    val notes: String?
)

data class SurveyItems(
    val aprox_percent_carpet_floor: Int?,
    val aprox_sqft_carpet_floor: Float?,
    val aprox_percent_tile_floor: Int?,
    val aprox_sqft_tile_floor: Float?,
    val aprox_percent_other_floor: Int?,
    val aprox_sqft_other_floor: Float?,
    val cleaning_hrs_per_night: String?,
    val supervision_per_night: String?,
    val management_per_hours: String?,
    val avg_hourly_rate: Float?,
    val daily_labor_budget: Int?,
    val cleaning_time_from: String?,
    val cleaning_time_to: String?,
    val special_cleaning_req: String?,
    val special_security_req: String?,
    val special_project_work_req: String?,
    val good_labor_source_avail: Boolean?,
    val transportation_problem: Boolean?,
    val employee_avail_extended_hrs: Boolean?,
    val building_owner_manager_extended_hrs: Boolean?,
    val non_eng_speak_employees: Boolean?,
    val languages: String?,
    val priorities: String?,
    val building_substantially_empty: String?,
    val current_start_time: String?,
    val service_schedule: String?,
    val notes: String?
)
