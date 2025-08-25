package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity
data class BuildingProfileSurveyItemEntity(
    @PrimaryKey
    val id: String,
    val building_profile_id: String,
    val aprox_percent_carpet_floor: Float,
    val aprox_sqft_carpet_floor: Float,
    val aprox_percent_tile_floor: Float,
    val aprox_sqft_tile_floor: Float,
    val aprox_percent_other_floor: Float,
    val aprox_sqft_other_floor: Float,
    val cleaning_hrs_per_night: String,
    val supervision_per_night: String,
    val management_per_hours: String,
    val avg_hourly_rate: Int,
    val daily_labor_budget: Int,
    val cleaning_time_from: String,
    val cleaning_time_to: String,
    val special_cleaning_req: String,
    val special_security_req: String,
    val special_project_work_req: String,
    val good_labor_source_avail: Boolean,
    val transportation_problem: Boolean,
    val employee_avail_extended_hrs: Boolean,
    val building_owner_manager_extended_hrs: Boolean,
    val non_eng_speak_employees: Boolean,
    val languages: String,
    val priorities: String,
    val building_substantially_empty: String,
    val current_start_time: String,
    val service_schedule: String,
    val notes: String,
    val active_status: String,
    val created_at: String,
    val updated_at: String
)
