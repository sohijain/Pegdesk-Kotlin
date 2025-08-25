package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class BuildingProfileLineItemEntity(
    @PrimaryKey
    val id: String,
    val building_profile_id: String,
    val total_sq_footage: Double,
    val no_of_floors: Int,
    val common_area_sq_footage: Double,
    val no_of_restrooms: Int,
    val clean_tenant_sq_footage: Double,
    val no_of_fixtures_in_rr: Int,
    val no_of_stairwells: Int,
    val no_of_toilets: Int,
    val stair_width: Double,
    val stair_length: Double,
    val no_of_urinals: Int,
    val stair_sqft: Double,
    val no_of_sinks: Int,
    val fte: Int,
    val no_of_fountains: Int,
    val elevator_sq_footage: Double,
    val no_of_elevators: Int,
    val type_of_floor: String,
    val primary_carpet_type: String,
    val carpet_manufacturer: String,
    val cut_pile_over_pad: String,
    val glue_down: String,
    val plush: String,
    val carpet_tile: String,
    val others: String,
    val notes: String,
    val active_status: String,
    val created_at: String,
    val updated_at: String,
    val isSync: Boolean
)
