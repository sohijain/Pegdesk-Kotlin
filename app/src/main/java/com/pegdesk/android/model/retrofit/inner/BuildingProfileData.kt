package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.convertDateToTZFormat
import com.pegdesk.android.convertDateToUtcTZFormat
import com.pegdesk.android.model.response.PhotoUrls
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.*
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.BuildingProfileSectionWithLineItems
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.BuildingProfileWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.TeamChecklistSectionWithLineItems
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.TeamChecklistWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.helpers.JSONHelper
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AccountData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.fromEntity
import com.pegdesk.android.repository.com.pegdesk.android.model.response.fromEntityToUserData
import java.io.Serializable
import java.util.Date
import java.util.UUID
import kotlin.math.roundToInt

data class BuildingProfileData(
    @SerializedName("id") val id: String,
    @SerializedName("user_id") val userId: String?,
    @SerializedName("building_name") var buildingName: String?,
    @SerializedName("address") var address: String?,
    @SerializedName("city") var city: String?,
    @SerializedName("state") var state: String?,
    @SerializedName("zip") var zip: String?,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("account_id") var accountId: String,
    @SerializedName("user") val user: com.pegdesk.android.repository.com.pegdesk.android.model.response.UserData?,
    @SerializedName("sections") var sections: List<SectionBuildingProfile>?,
    @SerializedName("surveyItems") val surveyItems: BuildingProfileSurveyItem?,
    @SerializedName("account") val account: AccountData?,
    @SerializedName("lineItems") val lineItems: BuildingProfileLineItem?
) : Serializable {
    fun toEntity(isSync: Boolean): BuildingProfileEntity {
        return BuildingProfileEntity(
            id, userId, buildingName!!, address!!, city!!, state!!,
            zip!!,
            activeStatus,
            createdAt,
            updatedAt,
            accountId,
            isSync
        )
    }

    fun getUploadGson(): JsonObject {

        val finalList = arrayListOf<SectionBuildingProfile>()
        this.sections?.forEach {
            // if (it.lineItems != null && it.lineItems?.count { it.columnValue != null } == it.lineItems?.count()) {
            val lineList =
                it.lineItems?.filter { it.columnValue != null }?.map { it.columnValue!! }
            it.total =
                if (lineList != null && lineList.size > 0) lineList.reduce { agg, x -> agg + x } else 0
            if (it.total!! > 0){
                finalList.add(it)
            }
            //  }
        }

        this.sections = finalList
        val arrayItem = ArrayList<BuildingProfileData>()
        arrayItem.add(this)
        val jsonObject = JsonObject()
        val dataArray = JsonArray()
        dataArray.add(this.toUploadGson())

        jsonObject.add("data", dataArray)

        JSONHelper.removeFields(jsonObject, listOf("uniqueFloorId"))


        return jsonObject
    }

    private fun toUploadGson(): JsonObject {
        val jsonObject = JsonObject()
        jsonObject.addProperty("id", id)
        jsonObject.addProperty("account_id", accountId)
        jsonObject.addProperty("user_id", userId)
        jsonObject.addProperty("building_name", buildingName)
        jsonObject.addProperty("address", address)
        jsonObject.addProperty("city", city)
        jsonObject.addProperty("state", state)
        jsonObject.addProperty("zip", zip)

        sections?.let {
            val jsonArray = JsonArray()
            it.forEach {
                val sectionObject = it.toUploadGson()
                if (sectionObject != null)
                    jsonArray.add(sectionObject)
            }
            jsonObject.add("sections", jsonArray)
        }

        lineItems?.let {
            jsonObject.add("lineItems", it.toUploadGson())
        }
        surveyItems?.let {
            jsonObject.add("surveyItems", it.toUploadGson())
        }
        return jsonObject
    }

    fun validateFields(): String? {
        if (buildingName.isNullOrBlank()) {
            return "Building Name is Required"
        } else if (address.isNullOrBlank()) {
            return "Address is Required"
        } else if (city.isNullOrBlank()) {
            return "City is Required"
        } else if (accountId.isNullOrBlank()) {
            return "Job is Required"
        } else if (state.isNullOrBlank()) {
            return "State is Required"
        } else if (zip.isNullOrBlank()) {
            return "Zip is Required"
        } else {
            //Check for survey Items error
            val surveyItemError = surveyItems?.validateFields()
            if (surveyItemError != null) {
                return surveyItemError
            } else {
                //Check line items errors
                val lineItemsError = lineItems?.validateFields()
                if (lineItemsError != null) {
                    return lineItemsError
                } else {
                    if (sections != null) {
                        var someFieldNotAdded = false
                        var commentsEmpty = false
                        for (item in sections!!) {
                            val atleastOneFiledLineItem =
                                item.lineItems?.find { it.columnValue != null }
                            val someThingNotFilled =
                                (item.lineItems?.filter { it.columnValue == null }?.size ?: 0) > 0
                            if (atleastOneFiledLineItem != null) {
                                if (someThingNotFilled) {
                                    someFieldNotAdded = true
                                    break
                                } else if (item.comments.isNullOrBlank()) {
                                    commentsEmpty = true
                                    break
                                }
                            }
                        }
                        if (someFieldNotAdded) {
                            return "Floor details for one or more areas not added"
                        } /*else if (commentsEmpty) {
                            return "Comments is not filled"
                        } */else {
                            return null
                        }
                    } else {
                        return null
                    }
                }
            }

        }
    }
}

data class BuildingSectionLineItem(
    @SerializedName("id") val id: String,
    @SerializedName("building_profile_sections_id") val buildingProfileSectionsId: String,
    @SerializedName("column_name") var columnName: String,
    @SerializedName("column_value") var columnValue: Int?,
    @SerializedName("sort") val sort: Int,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    var uniqueFloorId : String?
) : Serializable {
    fun toEntity(): BuildingProfileSectionLineItemEntity {
        return BuildingProfileSectionLineItemEntity(
            id, buildingProfileSectionsId, columnName, columnValue,
            sort,
            activeStatus,
            createdAt,
            updatedAt
        )
    }

    fun toUploadGson(): JsonObject {
        val jsonObject = JsonObject()
        jsonObject.addProperty("column_name", columnName)
        jsonObject.addProperty("column_value", columnValue)
        jsonObject.addProperty("sort", sort)
        return jsonObject
    }

}

fun BuildingProfileSectionLineItemEntity.fromEntity(): BuildingSectionLineItem {
    return BuildingSectionLineItem(
        id,
        building_profile_sections_id,
        column_name,
        column_value,
        sort,
        active_status,
        created_at,
        updated_at,
        null
    )
}

data class SectionBuildingProfile(
    @SerializedName("id") val id: String,
    @SerializedName("building_profile_id") val buildingProfileId: String,
    @SerializedName("area_name") val areaName: String,
    @SerializedName("total") var total: Int?,
    @SerializedName("comments") var comments: String?,
    @SerializedName("sort") val sort: Int,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("sectionLineItems") var lineItems: List<BuildingSectionLineItem>?
) : Serializable {
    fun toEntity(): BuildingProfileSectionEntity {
        return BuildingProfileSectionEntity(
            id, buildingProfileId, areaName, total,
            comments, sort,
            activeStatus,
            createdAt,
            updatedAt
        )
    }

    fun toUploadGson(): JsonObject? {
        val jsonObject = JsonObject()
        jsonObject.addProperty("area_name", areaName)
        jsonObject.addProperty("total", total)
        jsonObject.addProperty("comments", comments)

        lineItems?.let {
            val jsonArray = JsonArray()
            it.forEach { jsonArray.add(it.toUploadGson()) }
            jsonObject.add("sectionLineItems", jsonArray)
        }

        if (jsonObject.has("sectionLineItems") && jsonObject.get("sectionLineItems").isJsonArray && (jsonObject.get(
                "sectionLineItems"
            ) as JsonArray).size() > 0
        ) {
            return jsonObject
        } else {
            return null
        }
    }

}

fun BuildingProfileSectionEntity.fromEntity(): SectionBuildingProfile {
    return SectionBuildingProfile(
        id,
        building_profile_id,
        area_name,
        total,
        comments,
        sort,
        active_status,
        created_at,
        updated_at,
        null
    )
}

fun BuildingProfileSectionWithLineItems.fromEntity(): SectionBuildingProfile {
    buildingProfileSectionEntity.let {
        return SectionBuildingProfile(
            it.id,
            it.building_profile_id,
            it.area_name,
            it.total,
            it.comments,
            it.sort,
            it.active_status,
            it.created_at,
            it.updated_at,
            lineItems.map { it.fromEntity() })
    }
}

/*
fun BuildingProfileSectionLineItemEntity.fromEntity(): SectionBuildingProfile{
    lineItems.let {
        return SectionBuildingProfile(it.id,it.team_checklist_id,it.name, it.checked_count,it.total_count,it.sort,it.active_status,it.created_at,it.updated_at, lineItems.map { it.fromEntity() } )
    }
}*/

data class BuildingProfileSurveyItem(
    @SerializedName("id") val id: String,
    @SerializedName("building_profile_id") val buildingProfileId: String,
    @SerializedName("aprox_percent_carpet_floor") var aproxPercentCarpetFloor: Float,
    @SerializedName("aprox_sqft_carpet_floor") var aproxSqftCarpetFloor: Float,
    @SerializedName("aprox_percent_tile_floor") var aproxPercentTileFloor: Float,
    @SerializedName("aprox_sqft_tile_floor") var aproxSqftTileFloor: Float,
    @SerializedName("aprox_percent_other_floor") var aproxPercentOtherFloor: Float,
    @SerializedName("aprox_sqft_other_floor") var aproxSqftOtherFloor: Float,
    @SerializedName("cleaning_hrs_per_night") var cleaningHrsPerNight: String?,
    @SerializedName("supervision_per_night") var supervisionPerNight: String?,
    @SerializedName("management_per_hours") var managementPerHours: String?,
    @SerializedName("avg_hourly_rate") var avgHourlyRate: Int?,
    @SerializedName("daily_labor_budget") var dailyLaborBudget: Int?,
    @SerializedName("cleaning_time_from") var cleaningTimeFrom: String?,
    @SerializedName("cleaning_time_to") var cleaningTimeTo: String?,
    @SerializedName("special_cleaning_req") var specialCleaningReq: String?,
    @SerializedName("special_security_req") var specialSecurityReq: String?,
    @SerializedName("special_project_work_req") var specialProjectWorkReq: String?,
    @SerializedName("good_labor_source_avail") var goodLaborSourceAvail: Boolean?,
    @SerializedName("transportation_problem") var transportationProblem: Boolean?,
    @SerializedName("employee_avail_extended_hrs") var employeeAvailExtendedHrs: Boolean?,
    @SerializedName("building_owner_manager_extended_hrs") var buildingOwnerManagerExtendedHrs: Boolean?,
    @SerializedName("non_eng_speak_employees") var nonEngSpeakEmployees: Boolean?,
    @SerializedName("languages") var languages: String?,
    @SerializedName("priorities") var priorities: String?,
    @SerializedName("building_substantially_empty") var buildingSubstantiallyEmpty: String?,
    @SerializedName("current_start_time") var currentStartTime: String?,
    @SerializedName("service_schedule") var serviceSchedule: String?,
    @SerializedName("notes") var notes: String?,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String
) {
    fun toEntity(): BuildingProfileSurveyItemEntity {
        return BuildingProfileSurveyItemEntity(
            id,
            buildingProfileId,
            aproxPercentCarpetFloor!!,
            aproxSqftCarpetFloor!!,
            aproxPercentTileFloor!!,
            aproxSqftTileFloor!!,
            aproxPercentOtherFloor!!,
            aproxSqftOtherFloor!!,
            cleaningHrsPerNight!!,
            supervisionPerNight!!,
            managementPerHours!!,
            avgHourlyRate!!,
            dailyLaborBudget!!,
            cleaningTimeFrom!!,
            cleaningTimeTo!!,
            specialCleaningReq!!,
            specialSecurityReq!!,
            specialProjectWorkReq!!,
            goodLaborSourceAvail!!,
            transportationProblem!!,
            employeeAvailExtendedHrs!!,
            buildingOwnerManagerExtendedHrs!!,
            nonEngSpeakEmployees!!,
            languages!!,
            priorities!!,
            buildingSubstantiallyEmpty!!,
            currentStartTime!!,
            serviceSchedule!!,
            notes!!,
            activeStatus,
            createdAt,
            updatedAt
        )
    }

    fun validateFields(): String? {
        /* if (aproxPercentCarpetFloor == null) {
             return "Aprox percent carpet floor required"
         } else if (aproxSqftCarpetFloor == null) {
             return "Aprox sqft for carpet floor required"
         } else if (aproxPercentTileFloor == null) {
             return "Aprox percent for tile floor required"
         } else if (aproxSqftTileFloor == null) {
             return "Aprox sqft for tile floor required"
         } else if (aproxPercentOtherFloor == null) {
             return "Aprox percent for other floor required"
         } else if (aproxSqftOtherFloor == null) {
             return "Aprox sqft for other floor required"
         } else*/ if (avgHourlyRate == null) {
            return "Average hourly rate required"
        } else if (dailyLaborBudget == null) {
            return "Daily labot budget required"
        } else if (cleaningHrsPerNight.isNullOrBlank()) {
            return "Cleaning hours per night required"
        } else if (supervisionPerNight.isNullOrBlank()) {
            return "Supervison per night required"
        } else if (cleaningTimeFrom.isNullOrBlank()) {
            return "Cleaning time from required"
        } else if (cleaningTimeTo.isNullOrBlank()) {
            return "Cleaning time to required"
        } else if (specialCleaningReq.isNullOrBlank()) {
            return "Special Cleaning required"
        } else if (specialSecurityReq.isNullOrBlank()) {
            return "Special security required"
        } else if (specialProjectWorkReq.isNullOrBlank()) {
            return "Special project work required"
        } else if (goodLaborSourceAvail == null) {
            return "Good labor source available required"
        } else if (transportationProblem == null) {
            return "Transportation problem required"
        } else if (employeeAvailExtendedHrs == null) {
            return "Employee avail extended hours required"
        } else if (buildingOwnerManagerExtendedHrs == null) {
            return "Buidling Owner manager allows extended hours required"
        } else if (nonEngSpeakEmployees == null) {
            return "Non English Speaking Employees required"
        } else if (languages.isNullOrBlank()) {
            return "Languages required"
        } else if (priorities.isNullOrBlank()) {
            return "Priorities required"
        } else if (buildingSubstantiallyEmpty.isNullOrBlank()) {
            return "Building Empty required"
        } else if (currentStartTime.isNullOrBlank()) {
            return "Current Start Time required"
        } else if (serviceSchedule.isNullOrBlank()) {
            return "Service Schedule required"
        } else if (notes.isNullOrBlank()) {
            return "Notes required"
        } else {
            return null
        }

    }

    fun toUploadGson(): JsonObject {
        val jsonObject = JsonObject()
        jsonObject.addProperty("aprox_percent_carpet_floor", aproxPercentCarpetFloor)
        jsonObject.addProperty("aprox_sqft_carpet_floor", aproxSqftCarpetFloor)
        jsonObject.addProperty("aprox_percent_tile_floor", aproxPercentTileFloor)
        jsonObject.addProperty("aprox_sqft_tile_floor", aproxSqftTileFloor)
        jsonObject.addProperty("aprox_percent_other_floor", aproxPercentOtherFloor)
        jsonObject.addProperty("aprox_sqft_other_floor", aproxSqftOtherFloor)
        jsonObject.addProperty("cleaning_hrs_per_night", cleaningHrsPerNight)
        jsonObject.addProperty("supervision_per_night", supervisionPerNight)
        jsonObject.addProperty("management_per_hours", managementPerHours)
        jsonObject.addProperty("avg_hourly_rate", avgHourlyRate)
        jsonObject.addProperty("daily_labor_budget", dailyLaborBudget)
        jsonObject.addProperty("cleaning_time_from", cleaningTimeFrom)
        jsonObject.addProperty("cleaning_time_to", cleaningTimeTo)
        jsonObject.addProperty("special_cleaning_req", specialCleaningReq)
        jsonObject.addProperty("special_security_req", specialSecurityReq)
        jsonObject.addProperty("special_project_work_req", specialProjectWorkReq)
        jsonObject.addProperty("good_labor_source_avail", goodLaborSourceAvail)
        jsonObject.addProperty("transportation_problem", transportationProblem)
        jsonObject.addProperty("employee_avail_extended_hrs", employeeAvailExtendedHrs)
        jsonObject.addProperty(
            "building_owner_manager_extended_hrs",
            buildingOwnerManagerExtendedHrs
        )
        jsonObject.addProperty("non_eng_speak_employees", nonEngSpeakEmployees)
        jsonObject.addProperty("languages", languages)
        jsonObject.addProperty("priorities", priorities)
        jsonObject.addProperty("building_substantially_empty", buildingSubstantiallyEmpty)
        jsonObject.addProperty("current_start_time", currentStartTime)
        jsonObject.addProperty("service_schedule", serviceSchedule)
        jsonObject.addProperty("notes", notes)
        return jsonObject
    }


}

fun BuildingProfileSurveyItemEntity.fromEntity(): BuildingProfileSurveyItem {
    return BuildingProfileSurveyItem(
        id,
        building_profile_id,
        aprox_percent_carpet_floor,
        aprox_sqft_carpet_floor,
        aprox_percent_tile_floor,
        aprox_sqft_tile_floor,
        aprox_percent_other_floor,
        aprox_sqft_other_floor,
        cleaning_hrs_per_night,
        supervision_per_night,
        management_per_hours,
        avg_hourly_rate,
        daily_labor_budget,
        cleaning_time_from,
        cleaning_time_to,
        special_cleaning_req,
        special_security_req,
        special_project_work_req,
        good_labor_source_avail,
        transportation_problem,
        employee_avail_extended_hrs,
        building_owner_manager_extended_hrs,
        non_eng_speak_employees,
        languages,
        priorities,
        building_substantially_empty,
        current_start_time,
        service_schedule,
        notes,
        active_status,
        created_at,
        updated_at
    )
}

data class BuildingProfileLineItem(

    @field:SerializedName("notes")
    var notes: String? = null,

    @field:SerializedName("type_of_floor")
    var typeOfFloor: String? = null,

    @field:SerializedName("no_of_toilets")
    var noOfToilets: Int = 0,

    @field:SerializedName("no_of_fountains")
    var noOfFountains: Int = 0,

    @field:SerializedName("created_at")
    val createdAt: String? = null,

    @field:SerializedName("elevator_sq_footage")
    var elevatorSqFootage: Double? = null,

    @field:SerializedName("stair_length")
    var stairLength: Double? = null,

    @field:SerializedName("common_area_sq_footage")
    var commonAreaSqFootage: Double? = null,

    @field:SerializedName("plush")
    var plush: String? = null,

    @field:SerializedName("no_of_sinks")
    var noOfSinks: Int = 0,

    @field:SerializedName("updated_at")
    val updatedAt: String? = null,

    @field:SerializedName("no_of_floors")
    var noOfFloors: Int? = null,

    @field:SerializedName("fte")
    var fte: Int? = null,

    @field:SerializedName("carpet_tile")
    var carpetTile: String? = null,

    @field:SerializedName("id")
    val id: String? = null,

    @field:SerializedName("no_of_restrooms")
    var noOfRestrooms: Int = 0,

    @field:SerializedName("stair_sqft")
    var stairSqft: Double? = null,

    @field:SerializedName("others")
    var others: String? = null,

    @field:SerializedName("total_sq_footage")
    var totalSqFootage: Double? = null,

    @field:SerializedName("no_of_urinals")
    var noOfUrinals: Int = 0,

    @field:SerializedName("building_profile_id")
    val buildingProfileId: String? = null,

    @field:SerializedName("glue_down")
    var glueDown: String? = null,

    @field:SerializedName("no_of_fixtures_in_rr")
    var noOfFixturesInRr: Int = 0,

    @field:SerializedName("carpet_manufacturer")
    var carpetManufacturer: String? = null,

    @field:SerializedName("no_of_elevators")
    var noOfElevators: Int = 0,

    @field:SerializedName("active_status")
    val activeStatus: String? = null,

    @field:SerializedName("primary_carpet_type")
    var primaryCarpetType: String? = null,

    @field:SerializedName("cut_pile_over_pad")
    var cutPileOverPad: String? = null,

    @field:SerializedName("clean_tenant_sq_footage")
    var cleanTenantSqFootage: Double? = null,

    @field:SerializedName("stair_width")
    var stairWidth: Double? = null,

    @field:SerializedName("no_of_stairwells")
    var noOfStairwells: Int = 0
) {
    fun toEntity(isSync: Boolean): BuildingProfileLineItemEntity {
        return BuildingProfileLineItemEntity(
            id!!,
            buildingProfileId!!,
            totalSqFootage!!,
            noOfFloors!!,
            commonAreaSqFootage!!,
            noOfRestrooms!!,
            cleanTenantSqFootage!!,
            noOfFixturesInRr!!,
            noOfStairwells!!,
            noOfToilets!!,
            stairWidth!!,
            stairLength!!,
            noOfUrinals!!,
            stairSqft!!,
            noOfSinks!!,
            fte!!,
            noOfFountains!!,
            elevatorSqFootage!!,
            noOfElevators!!,
            typeOfFloor!!,
            primaryCarpetType!!,
            carpetManufacturer!!,
            cutPileOverPad!!,
            glueDown!!,
            plush!!,
            carpetTile!!,
            others!!,
            notes!!,
            activeStatus!!,
            createdAt!!,
            updatedAt!!,
            isSync
        )
    }

    fun validateFields(): String? {
        if (totalSqFootage == null) {
            return "Total square footage required"
        } else if (noOfFloors == null) {
            return "Number of floors required"
        } else if (commonAreaSqFootage == null) {
            return "Common area sqft required"
        } else if (noOfRestrooms == null) {
            return "Number of restroom required"
        } else /*if (cleanTenantSqFootage == null) {
            return "Clean tenant sqft required"
        } else if (noOfFixturesInRr == null) {
            return "Number of fixtures in RR required"
        } else if (noOfStairwells == null) {
            return "Number of stailwells required"
        } else if (noOfToilets == null) {
            return "Number of toilets required"
        } else */ if (stairWidth == null) {
            return "Stair required"
        } else if (stairLength == null) {
            return "Stair length required"
        } else/* if (noOfUrinals == null) {
            return "Number of urinals required"
        } else */ if (stairSqft == null) {
            return "Stair sqft required"
        } else /*if (noOfSinks == null) {
            return "Number of sinks required"
        } else */ if (fte == null) {
            return "FTE required"
        } else /*if (noOfFountains == null) {
            return "Number of fountains required"
        } else */ if (elevatorSqFootage == null) {
            return "Elevator sqft required"
        } else/* if (noOfElevators == null) {
            return "Number of elevators required"
        } else */ if (typeOfFloor.isNullOrBlank()) {
            return "Type of Floor required"
        } else if (primaryCarpetType.isNullOrBlank()) {
            return "Primary Carpet type required"
        } else if (carpetManufacturer.isNullOrBlank()) {
            return "Carpet Manufacturer required"
        } else if (cutPileOverPad.isNullOrBlank()) {
            return "Cut pile over pad required"
        } else if (glueDown.isNullOrBlank()) {
            return "Glue down required"
        } else if (plush.isNullOrBlank()) {
            return "Plush required"
        } else if (carpetTile.isNullOrBlank()) {
            return "Carpet tile required"
        } else if (others.isNullOrBlank()) {
            return "Others required"
        } else if (notes.isNullOrBlank()) {
            return "Notes required"
        } else {
            return null
        }
    }

    fun toUploadGson(): JsonObject {
        val jsonObject = JsonObject()
        jsonObject.addProperty("total_sq_footage", totalSqFootage)
        jsonObject.addProperty("no_of_floors", noOfFloors)
        jsonObject.addProperty("common_area_sq_footage", commonAreaSqFootage)
        jsonObject.addProperty("no_of_restrooms", noOfRestrooms)
        jsonObject.addProperty("clean_tenant_sq_footage", cleanTenantSqFootage)
        jsonObject.addProperty("no_of_fixtures_in_rr", noOfFixturesInRr)
        jsonObject.addProperty("no_of_stairwells", noOfStairwells)
        jsonObject.addProperty("no_of_toilets", noOfToilets)
        jsonObject.addProperty("stair_width", stairWidth)
        jsonObject.addProperty("stair_length", stairLength)
        jsonObject.addProperty("no_of_urinals", noOfUrinals)
        jsonObject.addProperty("stair_sqft", stairSqft)
        jsonObject.addProperty("no_of_sinks", noOfSinks)
        jsonObject.addProperty("fte", fte)
        jsonObject.addProperty("no_of_fountains", noOfFountains)
        jsonObject.addProperty("elevator_sq_footage", elevatorSqFootage)
        jsonObject.addProperty("no_of_elevators", noOfElevators)
        jsonObject.addProperty("type_of_floor", typeOfFloor)
        jsonObject.addProperty("primary_carpet_type", primaryCarpetType)
        jsonObject.addProperty("carpet_manufacturer", carpetManufacturer)
        jsonObject.addProperty("cut_pile_over_pad", cutPileOverPad)
        jsonObject.addProperty("glue_down", glueDown)
        jsonObject.addProperty("plush", plush)
        jsonObject.addProperty("carpet_tile", carpetTile)
        jsonObject.addProperty("others", others)
        jsonObject.addProperty("notes", notes)
        return jsonObject
    }
}

fun BuildingProfileLineItemEntity.fromEntity(): BuildingProfileLineItem {
    return BuildingProfileLineItem(
        notes,
        type_of_floor,
        no_of_toilets,
        no_of_fountains,
        created_at,
        elevator_sq_footage,
        stair_length,
        common_area_sq_footage,
        plush,
        no_of_sinks,
        updated_at,
        no_of_floors,
        fte,
        carpet_tile,
        id,
        no_of_restrooms,
        stair_sqft,
        others,
        total_sq_footage,
        no_of_urinals,
        building_profile_id,
        glue_down,
        no_of_fixtures_in_rr,
        carpet_manufacturer,
        no_of_elevators,
        active_status,
        primary_carpet_type,
        cut_pile_over_pad,
        clean_tenant_sq_footage,
        stair_width,
        no_of_stairwells
    )
}

data class BuildingProfileAccount(
    @SerializedName("id") val id: String,
    @SerializedName("email") val email: String?,
    @SerializedName("name") val name: String?,
    @SerializedName("first_name") val firstName: String?,
    @SerializedName("last_name") val lastName: String?,
    @SerializedName("photo_path") val photoPath: String?,
    @SerializedName("phone_number") val phoneNumber: String?,
    @SerializedName("active_status") val activeStatus: String?,
    @SerializedName("contact2_FN") val contact2_FN: String?,
    @SerializedName("contact2_LN") val contact2_LN: String?,
    @SerializedName("contact2_email") val contact2_email: String?,
    @SerializedName("contact2_phone") val contact2_phone: String?,
    @SerializedName("account_number") val accountNumber: String?,
    @SerializedName("user_id") val userId: String?,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("updated_at") val updatedAt: String?,
    @SerializedName("region_id") val regionId: String?,
    @SerializedName("company_id") val companyId: String?,
    @SerializedName("last_ref") val lastRef: Int?,
    @SerializedName("token") val token: String?,
    @SerializedName("timezone") val timezone: String?,
    @SerializedName("timezone_config_id") val timezoneConfigId: String?,
    @SerializedName("mode") val mode: String?,
    @SerializedName("owner_user_id") val ownerUserId: String?
) {
    fun toEntity(): BuildingProfileAccountEntity {
        return BuildingProfileAccountEntity(
            id, email, name, firstName, lastName, photoPath, phoneNumber,
            activeStatus, contact2_FN, contact2_LN, contact2_email, contact2_phone, accountNumber,
            userId, createdAt, updatedAt, regionId, companyId, lastRef, token,
            timezone, timezoneConfigId, mode, ownerUserId
        )
    }

}

fun BuildingProfileAccountEntity.fromEntity(): BuildingProfileAccount {
    return BuildingProfileAccount(
        id,
        email,
        name,
        first_name,
        last_name,
        photo_path,
        phone_number,
        active_status,
        contact2_FN,
        contact2_LN,
        contact2_email,
        contact2_phone,
        account_number,
        user_id,
        created_at,
        updated_at,
        region_id,
        company_id,
        last_ref,
        token,
        timezone,
        timezone_config_id,
        mode,
        owner_user_id
    )
}


fun BuildingProfileWithAllAttributes.fromEntity(): BuildingProfileData {
    return BuildingProfileData(
        buildingProfileEntity.id, buildingProfileEntity.user_id,
        buildingProfileEntity.building_name,
        buildingProfileEntity.address,
        buildingProfileEntity.city,
        buildingProfileEntity.state,
        buildingProfileEntity.zip,
        buildingProfileEntity.active_status,
        buildingProfileEntity.created_at,
        buildingProfileEntity.updated_at,
        buildingProfileEntity.account_id,
        user?.fromEntityToUserData(),
        sections.map { it.fromEntity() },
        buildingProfileSurveyItemEntity?.fromEntity(),
        buildingProfileAccountEntity?.fromEntity(),
        buildingProfileLineItemEntity?.fromEntity()
    )
}


// Create Building profile data items
data class CreateBuildingProfileData(
    var building_name: String? = null,
    var address: String? = null,
    var city: String? = null,
    var account_id: String? = null,
    var state: String? = null,
    var zip: String? = null,
    var sections: List<CreateBuildingProfileSection> = arrayListOf<CreateBuildingProfileSection>(),
    var lineItems: CreateBuildingProfileLineItem = CreateBuildingProfileLineItem(),
    var surveyItems: CreateBuildingProfileSurveyItem = CreateBuildingProfileSurveyItem()
) {
    fun validateFields(): String? {

        if (building_name.isNullOrBlank()) {
            return "Building Name is Required"
        } else if (address.isNullOrBlank()) {
            return "Address is Required"
        } else if (city.isNullOrBlank()) {
            return "City is Required"
        } else if (account_id.isNullOrBlank()) {
            return "Job is Required"
        } else if (state.isNullOrBlank()) {
            return "State is Required"
        } else if (zip.isNullOrBlank()) {
            return "Zip is Required"
        } else {
            //Check for survey Items error
            val surveyItemError = surveyItems.validateFields()
            if (surveyItemError != null) {
                return surveyItemError
            } else {
                //Check line items errors
                val lineItemsError = lineItems.validateFields()
                if (lineItemsError != null) {
                    return lineItemsError
                } else {
                    var someFieldNotAdded = false
                    var commentsEmpty = false
                    for (item in sections) {
                        val atleastOneFiledLineItem =
                            item.sectionLineItems.find { it.column_value != null }
                        val someThingNotFilled =
                            item.sectionLineItems.filter { it.column_value == null }.size > 0
                        if (atleastOneFiledLineItem != null) {
                            if (someThingNotFilled) {
                                someFieldNotAdded = true
                                break
                            } else if (item.comments.isNullOrBlank()) {
                                commentsEmpty = true
                                break
                            }
                        }
                    }
                    if (someFieldNotAdded) {
                        return "Floor details for one or more areas not added"
                    }/* else if (commentsEmpty) {
                        return "Comments is not filled"
                    } */else {
                        return null
                    }
                }
            }

        }
    }

    fun getUploadGson(): JsonObject {

        val finalList = arrayListOf<CreateBuildingProfileSection>()
        this.sections.forEach {
            // if (it.sectionLineItems.count { it.column_value != null } == it.sectionLineItems.count()) {
            val lineList =
                it.sectionLineItems.filter { it.column_value != null }.map { it.column_value!! }
            it.total = if (lineList.size > 0) lineList.reduce { agg, x -> agg + x } else 0
            if (it.total!! > 0) {
                finalList.add(it)
            }
            // }
        }

        this.sections = finalList
        val arrayItem = ArrayList<CreateBuildingProfileData>()
        arrayItem.add(this)
        val gson = Gson()
        val json =
            gson.toJson(BuildingDataWrapper(arrayItem.toList()))
        val jsonObject =  gson.fromJson(json, JsonObject::class.java)
        JSONHelper.removeFields(jsonObject, listOf("uniqueFloorId"))
        return jsonObject
    }

    data class BuildingDataWrapper(
        val data: List<CreateBuildingProfileData>
    )

    fun toEntity(userId: String): BuildingProfileWithAllAttributes {
        val buildingProfileEntityId = PegDeskApp.getLocalID()
        val buildingProfileEntity = BuildingProfileEntity(
            buildingProfileEntityId,
            userId,
            building_name!!,
            address!!,
            city!!,
            state!!,
            zip!!,
            "active",
            Date().convertDateToUtcTZFormat(),
            Date().convertDateToUtcTZFormat(),
            account_id!!,
            false
        )
        val buildingProfileSurveyItemEntity = BuildingProfileSurveyItemEntity(
            PegDeskApp.getLocalID(),
            buildingProfileEntityId,
            surveyItems.aprox_percent_carpet_floor!!.toFloat(),
            surveyItems.aprox_sqft_carpet_floor!!.toFloat(),
            surveyItems.aprox_percent_tile_floor!!.toFloat(),
            surveyItems.aprox_sqft_tile_floor!!.toFloat(),
            surveyItems.aprox_percent_other_floor!!.toFloat(),
            surveyItems.aprox_sqft_other_floor!!.toFloat(),
            surveyItems.cleaning_hrs_per_night!!,
            surveyItems.supervision_per_night!!,
            surveyItems.management_per_hours!!,
            surveyItems.avg_hourly_rate!!.roundToInt(),
            surveyItems.daily_labor_budget!!,
            surveyItems.cleaning_time_from!!,
            surveyItems.cleaning_time_to!!,
            surveyItems.special_cleaning_req!!,
            surveyItems.special_security_req!!,
            surveyItems.special_project_work_req!!,
            surveyItems.good_labor_source_avail!!,
            surveyItems.transportation_problem!!,
            surveyItems.employee_avail_extended_hrs!!,
            surveyItems.building_owner_manager_extended_hrs!!,
            surveyItems.non_eng_speak_employees!!,
            surveyItems.languages!!,
            surveyItems.priorities!!,
            surveyItems.building_substantially_empty!!,
            surveyItems.current_start_time!!,
            surveyItems.service_schedule!!,
            surveyItems.notes!!,
            "active",
            Date().convertDateToUtcTZFormat(),
            Date().convertDateToUtcTZFormat()
        )
        val buildingProfileSections: ArrayList<BuildingProfileSectionWithLineItems> = arrayListOf()

        sections.forEachIndexed { index, it ->
            val sectionEntityId = PegDeskApp.getLocalID()
            val buildingProfileSectionEntity = BuildingProfileSectionEntity(
                sectionEntityId,
                buildingProfileEntityId,
                it.area_name ?: "",
                it.total ?: it.calculateTotal(),
                it.comments ?: "",
                index + 1,
                "active",
                Date().convertDateToUtcTZFormat(),
                Date().convertDateToUtcTZFormat()
            )
            val buildingProfileSectionLineItemEntityList: ArrayList<BuildingProfileSectionLineItemEntity> =
                arrayListOf()
            it.sectionLineItems.forEach {
                buildingProfileSectionLineItemEntityList.add(
                    BuildingProfileSectionLineItemEntity(
                        PegDeskApp.getLocalID(),
                        sectionEntityId,
                        it.column_name ?: "",
                        it.column_value,
                        it.sort ?: 0,
                        "active",
                        Date().convertDateToUtcTZFormat(),
                        Date().convertDateToUtcTZFormat()
                    )
                )
            }
            buildingProfileSections.add(
                BuildingProfileSectionWithLineItems(
                    buildingProfileSectionEntity,
                    buildingProfileSectionLineItemEntityList
                )
            )
        }

        val buildingProfileLineItemEntity = BuildingProfileLineItemEntity(
            PegDeskApp.getLocalID(),
            buildingProfileEntityId,
            lineItems.total_sq_footage!!,
            lineItems.no_of_floors!!,
            lineItems.common_area_sq_footage!!,
            lineItems.no_of_restrooms!!,
            lineItems.clean_tenant_sq_footage!!.toDouble(),
            lineItems.no_of_fixtures_in_rr!!,
            lineItems.no_of_stairwells!!,
            lineItems.no_of_toilets!!,
            lineItems.stair_width!!,
            lineItems.stair_length!!,
            lineItems.no_of_urinals!!,
            lineItems.stair_sqft!!,
            lineItems.no_of_sinks!!,
            lineItems.fte!!,
            lineItems.no_of_fountains!!,
            lineItems.elevator_sq_footage!!,
            lineItems.no_of_elevators!!,
            lineItems.type_of_floor!!,
            lineItems.primary_carpet_type!!,
            lineItems.carpet_manufacturer!!,
            lineItems.cut_pile_over_pad!!,
            lineItems.glue_down!!,
            lineItems.plush!!,
            lineItems.carpet_tile!!,
            lineItems.others!!,
            lineItems.notes!!,
            "active",
            Date().convertDateToUtcTZFormat(),
            Date().convertDateToUtcTZFormat(),
            false
        )

        return BuildingProfileWithAllAttributes(
            buildingProfileEntity,
            null,
            buildingProfileSurveyItemEntity,
            buildingProfileLineItemEntity,
            null,
            buildingProfileSections
        )
    }
}

fun BuildingProfileWithAllAttributes.fromEntityToCreateRequest(): CreateBuildingProfileData {

    val sectionsList =
        arrayListOf<CreateBuildingProfileSection>()

    sections.forEach {
        val lineItems = arrayListOf<CreateBuildingProfileSectionLineItem>()
        it.lineItems.forEach {
            val lineItem =
                CreateBuildingProfileSectionLineItem(it.column_name, it.column_value, it.sort,null)
            lineItems.add(lineItem)
        }
        var total: Int = 0
        val filteredList = lineItems.filter { it.column_value != null }
        if (filteredList.size > 0) {
            total = filteredList.map { it.column_value!! }.reduce { acc, x -> acc + x }
        }
        val section = CreateBuildingProfileSection(
            it.buildingProfileSectionEntity.area_name,
            total,
            it.buildingProfileSectionEntity.comments,
            lineItems
        )
        sectionsList.add(section)
    }

    val lineItems: CreateBuildingProfileLineItem = CreateBuildingProfileLineItem(
        buildingProfileLineItemEntity?.total_sq_footage,
        buildingProfileLineItemEntity?.no_of_floors,
        buildingProfileLineItemEntity?.common_area_sq_footage,
        buildingProfileLineItemEntity?.no_of_restrooms ?: 0,
        buildingProfileLineItemEntity?.clean_tenant_sq_footage?.toInt(),
        buildingProfileLineItemEntity?.no_of_fixtures_in_rr ?: 0,
        buildingProfileLineItemEntity?.no_of_stairwells ?: 0,
        buildingProfileLineItemEntity?.no_of_toilets ?: 0,
        buildingProfileLineItemEntity?.stair_width,
        buildingProfileLineItemEntity?.stair_length,
        buildingProfileLineItemEntity?.no_of_urinals ?: 0,
        buildingProfileLineItemEntity?.stair_sqft,
        buildingProfileLineItemEntity?.no_of_sinks ?: 0,
        buildingProfileLineItemEntity?.fte,
        buildingProfileLineItemEntity?.no_of_fountains ?: 0,
        buildingProfileLineItemEntity?.elevator_sq_footage,
        buildingProfileLineItemEntity?.no_of_elevators ?: 0,
        buildingProfileLineItemEntity?.type_of_floor,
        buildingProfileLineItemEntity?.primary_carpet_type,
        buildingProfileLineItemEntity?.carpet_manufacturer,
        buildingProfileLineItemEntity?.cut_pile_over_pad,
        buildingProfileLineItemEntity?.glue_down,
        buildingProfileLineItemEntity?.plush,
        buildingProfileLineItemEntity?.carpet_tile,
        buildingProfileLineItemEntity?.others,
        buildingProfileLineItemEntity?.notes
    )
    val surveyItems: CreateBuildingProfileSurveyItem = CreateBuildingProfileSurveyItem(
        buildingProfileSurveyItemEntity?.aprox_percent_carpet_floor?.roundToInt() ?: 0,
        buildingProfileSurveyItemEntity?.aprox_sqft_carpet_floor?.roundToInt() ?: 0,
        buildingProfileSurveyItemEntity?.aprox_percent_tile_floor?.roundToInt() ?: 0,
        buildingProfileSurveyItemEntity?.aprox_sqft_tile_floor?.roundToInt() ?: 0,
        buildingProfileSurveyItemEntity?.aprox_percent_other_floor?.roundToInt() ?: 0,
        buildingProfileSurveyItemEntity?.aprox_sqft_other_floor?.roundToInt() ?: 0,
        buildingProfileSurveyItemEntity?.avg_hourly_rate?.toDouble(),
        buildingProfileSurveyItemEntity?.daily_labor_budget,
        buildingProfileSurveyItemEntity?.cleaning_hrs_per_night,
        buildingProfileSurveyItemEntity?.supervision_per_night,
        buildingProfileSurveyItemEntity?.management_per_hours,
        buildingProfileSurveyItemEntity?.cleaning_time_from,
        buildingProfileSurveyItemEntity?.cleaning_time_to,
        buildingProfileSurveyItemEntity?.special_cleaning_req,
        buildingProfileSurveyItemEntity?.special_security_req,
        buildingProfileSurveyItemEntity?.special_project_work_req,
        buildingProfileSurveyItemEntity?.good_labor_source_avail,
        buildingProfileSurveyItemEntity?.transportation_problem,
        buildingProfileSurveyItemEntity?.employee_avail_extended_hrs,
        buildingProfileSurveyItemEntity?.building_owner_manager_extended_hrs,
        buildingProfileSurveyItemEntity?.non_eng_speak_employees,
        buildingProfileSurveyItemEntity?.languages,
        buildingProfileSurveyItemEntity?.priorities,
        buildingProfileSurveyItemEntity?.building_substantially_empty,
        buildingProfileSurveyItemEntity?.current_start_time,
        buildingProfileSurveyItemEntity?.service_schedule,
        buildingProfileSurveyItemEntity?.notes
    )

    return CreateBuildingProfileData(
        buildingProfileEntity.building_name,
        buildingProfileEntity.address,
        buildingProfileEntity.city,
        buildingProfileEntity.account_id,
        buildingProfileEntity.state,
        buildingProfileEntity.zip,
        sectionsList,
        lineItems,
        surveyItems
    )
}

data class CreateBuildingProfileSection(
    var area_name: String? = null, //From drop down like restroom, urinals , utility etc
    var total: Int? = null,
    var comments: String? = null,
    var sectionLineItems: List<CreateBuildingProfileSectionLineItem> = arrayListOf()

) : Serializable {
    fun calculateTotal(): Int {

        if (sectionLineItems.size > 0) {
            val list = sectionLineItems.filter { it.column_value != null }.map { it.column_value!! }
            if (list.size > 0) {
                return list.reduce { acc, i -> acc + i }
            } else {
                return 0
            }
        } else {
            return 0
        }
    }
}

data class CreateBuildingProfileSectionLineItem(
    var column_name: String? = null,
    var column_value: Int? = null,
    var sort: Int? = null,
    var uniqueFloorId: String?
) : Serializable

data class CreateBuildingProfileLineItem(
    var total_sq_footage: Double? = null,
    var no_of_floors: Int? = null,
    var common_area_sq_footage: Double? = null,
    var no_of_restrooms: Int = 0,
    var clean_tenant_sq_footage: Int? = null,
    var no_of_fixtures_in_rr: Int = 0,
    var no_of_stairwells: Int = 0,
    var no_of_toilets: Int = 0,
    var stair_width: Double? = null,
    var stair_length: Double? = null,
    var no_of_urinals: Int = 0,
    var stair_sqft: Double? = null,
    var no_of_sinks: Int = 0,
    var fte: Int? = null,
    var no_of_fountains: Int = 0,
    var elevator_sq_footage: Double? = null,
    var no_of_elevators: Int = 0,
    var type_of_floor: String? = null,
    var primary_carpet_type: String? = null,
    var carpet_manufacturer: String? = null,
    var cut_pile_over_pad: String? = null,
    var glue_down: String? = null,
    var plush: String? = null,
    var carpet_tile: String? = null,
    var others: String? = null,
    var notes: String? = null,
) {
    fun validateFields(): String? {
        if (total_sq_footage == null) {
            return "Total square footage required"
        } else if (no_of_floors == null) {
            return "Number of floors required"
        } else if (common_area_sq_footage == null) {
            return "Common area sqft required"
        } else /* if (no_of_restrooms == null) {
            return "Number of restroom required"
        } else if (clean_tenant_sq_footage == null) {
            return "Clean tenant sqft required"
        } else if (no_of_fixtures_in_rr == null) {
            return "Number of fixtures in RR required"
        } else if (no_of_stairwells == null) {
            return "Number of stailwells required"
        } else if (no_of_toilets == null) {
            return "Number of toilets required"
        } else */ if (stair_width == null) {
            return "Stair required"
        } else if (stair_length == null) {
            return "Stair length required"
        } else /*if (no_of_urinals == null) {
            return "Number of urinals required"
        } else */ if (stair_sqft == null) {
            return "Stair sqft required"
        } else /*if (no_of_sinks == null) {
            return "Number of sinks required"
        } else*/ if (fte == null) {
            return "FTE required"
        } else/* if (no_of_fountains == null) {
            return "Number of fountains required"
        } else */ if (elevator_sq_footage == null) {
            return "Elevator sqft required"
        } else/* if (no_of_elevators == null) {
            return "Number of elevators required"
        } else */ if (type_of_floor.isNullOrBlank()) {
            return "Type of Floor required"
        } else if (primary_carpet_type.isNullOrBlank()) {
            return "Primary Carpet type required"
        } else if (carpet_manufacturer.isNullOrBlank()) {
            return "Carpet Manufacturer required"
        } else if (cut_pile_over_pad.isNullOrBlank()) {
            return "Cut pile over pad required"
        } else if (glue_down.isNullOrBlank()) {
            return "Glue down required"
        } else if (plush.isNullOrBlank()) {
            return "Plush required"
        } else if (carpet_tile.isNullOrBlank()) {
            return "Carpet tile required"
        } else if (others.isNullOrBlank()) {
            return "Others required"
        } else if (notes.isNullOrBlank()) {
            return "Notes required"
        } else {
            return null
        }
    }
}

data class CreateBuildingProfileSurveyItem(
    var aprox_percent_carpet_floor: Int = 0,
    var aprox_sqft_carpet_floor: Int = 0,
    var aprox_percent_tile_floor: Int = 0,
    var aprox_sqft_tile_floor: Int = 0,
    var aprox_percent_other_floor: Int = 0,
    var aprox_sqft_other_floor: Int = 0,
    var avg_hourly_rate: Double? = null,
    var daily_labor_budget: Int? = null,
    var cleaning_hrs_per_night: String? = null,
    var supervision_per_night: String? = null,
    var management_per_hours: String? = null,
    var cleaning_time_from: String? = null,
    var cleaning_time_to: String? = null,
    var special_cleaning_req: String? = null,
    var special_security_req: String? = null,
    var special_project_work_req: String? = null,
    var good_labor_source_avail: Boolean? = null,
    var transportation_problem: Boolean? = null,
    var employee_avail_extended_hrs: Boolean? = null,
    var building_owner_manager_extended_hrs: Boolean? = null,
    var non_eng_speak_employees: Boolean? = null,
    var languages: String? = null,
    var priorities: String? = null,
    var building_substantially_empty: String? = null,
    var current_start_time: String? = null,
    var service_schedule: String? = null,
    var notes: String? = null,
) {
    fun validateFields(): String? {
        /*if (aprox_percent_carpet_floor == null) {
            return "Aprox percent carpet floor required"
        } else if (aprox_sqft_carpet_floor == null) {
            return "Aprox sqft for carpet floor required"
        } else if (aprox_percent_tile_floor == null) {
            return "Aprox percent for tile floor required"
        } else if (aprox_sqft_tile_floor == null) {
            return "Aprox sqft for tile floor required"
        } else if (aprox_percent_other_floor == null) {
            return "Aprox percent for other floor required"
        } else if (aprox_sqft_other_floor == null) {
            return "Aprox sqft for other floor required"
        } else*/ if (avg_hourly_rate == null) {
            return "Average hourly rate required"
        } else if (daily_labor_budget == null) {
            return "Daily labot budget required"
        } else if (cleaning_hrs_per_night.isNullOrBlank()) {
            return "Cleaning hours per night required"
        } else if (supervision_per_night.isNullOrBlank()) {
            return "Supervison per night required"
        } else if (cleaning_time_from.isNullOrBlank()) {
            return "Cleaning time from required"
        } else if (cleaning_time_to.isNullOrBlank()) {
            return "Cleaning time to required"
        } else if (special_cleaning_req.isNullOrBlank()) {
            return "Special Cleaning required"
        } else if (special_security_req.isNullOrBlank()) {
            return "Special security required"
        } else if (special_project_work_req.isNullOrBlank()) {
            return "Special project work required"
        } else if (good_labor_source_avail == null) {
            return "Good labor source available required"
        } else if (transportation_problem == null) {
            return "Transportation problem required"
        } else if (employee_avail_extended_hrs == null) {
            return "Employee avail extended hours required"
        } else if (building_owner_manager_extended_hrs == null) {
            return "Buidling Owner manager allows extended hours required"
        } else if (non_eng_speak_employees == null) {
            return "Non English Speaking Employees required"
        } else if (languages.isNullOrBlank()) {
            return "Languages required"
        } else if (priorities.isNullOrBlank()) {
            return "Priorities required"
        } else if (building_substantially_empty.isNullOrBlank()) {
            return "Building Empty required"
        } else if (current_start_time.isNullOrBlank()) {
            return "Current Start Time required"
        } else if (service_schedule.isNullOrBlank()) {
            return "Service Schedule required"
        } else if (notes.isNullOrBlank()) {
            return "Notes required"
        } else {
            return null
        }

    }
}

data class FloorItem(var id: Int, var value: String, var uniqueId: String = UUID.randomUUID().toString())
