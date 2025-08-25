package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import android.content.Context
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.convertDateToUtcTZFormat
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.model.retrofit.inner.fromEntityToUserItem
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.*
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.CoreMapsJobCardDataWithAllAttribute
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.JobCardListWithAllAttribute
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.SectionDataWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.helpers.JSONHelper
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AccountData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.fromEntity
import java.io.Serializable
import java.util.Date

data class JobCardData(
    @SerializedName("id") val id: String,
    @SerializedName("user_id") val userId: String?,
    @SerializedName("type") var type: String,
    @SerializedName("version_date") var versionDate: String,
    @SerializedName("by") var by: String,
    @SerializedName("account_id") var accountId: String,
    @SerializedName("location") var location: String,
    @SerializedName("team") var team: String,
    @SerializedName("shift_hours") var shiftHours: String,
    @SerializedName("start_time") var startTime: String?,
    @SerializedName("finish_time") var finishTime: String?,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("user") val user: UserItem?,
    @SerializedName("sections") val sectionData: ArrayList<SectionDataJobCardData>?,
    @SerializedName("account") val account: AccountData?,
    @SerializedName("coreMaps") val coreMaps: CoreMapsJobCardData?,
    @SerializedName("tasks") val tasks: TasksDataJobCardData?,
) {
    /* fun toEntity(isSync: Boolean): JobCardEntity {
         return JobCardEntity(
             id,
             userId,
             type,
             versionDate,
             by,
             accountId,
             location,
             team,
             shiftHours,
             startTime,
             finishTime,
             activeStatus,
             createdAt,
             updatedAt,
             isSync
         )

     }*/

    fun toEntity(isSync: Boolean): JobCardListWithAllAttribute {
        val jobCardEntity = JobCardEntity(
            id,
            userId,
            type,
            versionDate,
            by,
            accountId,
            location,
            team,
            shiftHours,
            startTime,
            finishTime,
            activeStatus,
            createdAt,
            updatedAt,
            isSync
        )

        val sectionsList = sectionData?.map { it.toEntity() } ?: listOf()
        return JobCardListWithAllAttribute(
            jobCardEntity,
            user?.toEntity(),
            sectionsList,
            account?.toEntity(),
            coreMaps?.toEntity(),
            tasks?.toEntity()
        )
    }
    fun validateSectionData(): String {
        return if (sectionData?.size == 5/* && sectionData.all { it.isValid() == null }*/) {
            "" // Return message indicating success
        } else {
           /* val invalidSections = sectionData?.filter { it.isValid() != null }
            val errorMessage = invalidSections?.joinToString(separator = "\n") { "${it.tableHeader}: ${it.isValid()}" }*/
            "Please Setup All Days" // Return message indicating failure with specific error messages
        }
    }
    fun validateFields(context: Context): String? {
        if (type.isBlank()) {
            return context.getString(R.string.select_type)
        } else if (versionDate.isBlank()) {
            return context.getString(R.string.select_ver)
        } else if (by.isBlank()) {
            return context.getString(R.string.select_by)
        } else if (accountId.isBlank()) {
            return context.getString(R.string.select_facility)
        } else if (location.isNullOrBlank()) {
            return context.getString(R.string.select_locations)
        } else if (shiftHours.isNullOrEmpty()) {
            return context.getString(R.string.select_shift_hours)
        } else if (shiftHours!!.toInt() > 24) {
            return "Hours must be between one to twenty four"
        } else if (team.isNullOrBlank()) {
            return context.getString(R.string.select_team)
        } else if (startTime.isNullOrBlank()) {
            return context.getString(R.string.select_start_time)
        } else if (finishTime.isNullOrBlank()) {
            return context.getString(R.string.select_finish_time)
        } else if (coreMaps?.coreMap1.isNullOrBlank()) {
            return context.getString(R.string.select_coreMap1)
        } else if (coreMaps?.coreMap2.isNullOrBlank()) {
            return context.getString(R.string.select_coreMap2)
        } else if (coreMaps?.coreMap3.isNullOrBlank()) {
            return context.getString(R.string.select_coreMap3)
        } else if (coreMaps?.coreMap4.isNullOrBlank()) {
            return context.getString(R.string.select_coreMap4)
        } else if (coreMaps?.notes?.notes1.isNullOrBlank()) {
            return context.getString(R.string.select_notes1)
        } else if (coreMaps?.notes?.notes2.isNullOrBlank()) {
            return context.getString(R.string.select_notes2)
        } else if (coreMaps?.notes?.notes3.isNullOrBlank()) {
            return context.getString(R.string.select_notes3)
        } else if (coreMaps?.notes?.notes4.isNullOrBlank()) {
            return context.getString(R.string.select_notes4)
        } else {
            if(type != "Utility") {
                 if (tasks?.shiftLength.isNullOrBlank()) {
                    return context.getString(R.string.select_shift_length_min)
                } else if (tasks?.detailTime.isNullOrBlank()) {
                    return context.getString(R.string.select_mon_thu)
                } else if (tasks?.fridayProjectTime.isNullOrBlank()) {
                    return context.getString(R.string.select_friday_time)
                } else if (tasks?.routineTime3c.isNullOrBlank()) {
                    return context.getString(R.string.select_routine_time)
                } else if (tasks?.routineTime4c.isNullOrBlank()) {
                    return context.getString(R.string.select_routine_time_4)
                }
            }
                val startCal = DateHelper.convertServerTimeToCalendar(startTime!!)
            val endCal = DateHelper.convertServerTimeToCalendar(finishTime!!)
            if (startCal == null || endCal == null || startCal.after(endCal)) {
                return "Start Time should be before finish time"
            } else {
                return null
            }
        }
    }

    fun toUploadJson(): JsonObject {
        val arrArray = ArrayList<JobCardData>()
        arrArray.add(this)
        val gson = Gson()
        val json =
            gson.toJson(DataWrapper(data = arrArray))

        val gsonObject =
            gson.fromJson(json, JsonObject::class.java)

        val list = arrayListOf("account", "created_at", "updated_at", "active_status", "user")

        if(this.tasks!=null && this.tasks.anyDetailsNull()){
            list.add("tasks")
        }

        JSONHelper.removeFields(gsonObject, list)



        return gsonObject
    }

    data class DataWrapper(
        val data: List<JobCardData>
    )

}

/*data class UserDataJobCardData(
    @SerializedName("id") val id: String,
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String,
    @SerializedName("email") val email: String,

) {
    fun toEntity(): UserJobCardEntity {
        return UserJobCardEntity(
            id,  firstName,lastName, email,
        )
    }


}
    }*/


/*data class AccountJobCardData(
    @SerializedName("id") val id: String,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("account_number") val accountNumber: String,
    @SerializedName("timezone") val timezone: String,
    @SerializedName("name") val name: String
) {
    fun accountJobCardEntity(): AccountEntity {
        return AccountEntity(
            id,
            activeStatus,
            accountNumber,
            timezone,
            name,
            null
        )
    }

}*/


data class CoreMapsJobCardData(
    @SerializedName("id") val id: String,
    @SerializedName("job_core_maps_cards_id") val jobCoreMapsCardsId: String,
    @SerializedName("core_map_1") var coreMap1: String,
    @SerializedName("core_map_2") var coreMap2: String,
    @SerializedName("core_map_3") var coreMap3: String,
    @SerializedName("core_map_4") var coreMap4: String,
    @SerializedName("active_status") val coreMapsActiveStatus: String,
    @SerializedName("created_at") val coreMapsCreatedAt: String,
    @SerializedName("updated_at") val coreMapsUpdatedAt: String,
    @SerializedName("notes") val notes: NotesDataJobCardData,
) {
    fun toCoreMapsJobEntity(): JobCardCoreMapsEntity {
        return JobCardCoreMapsEntity(
            id,
            jobCoreMapsCardsId,
            coreMap1,
            coreMap2,
            coreMap3,
            coreMap4,
            coreMapsActiveStatus,
            coreMapsCreatedAt,
            coreMapsUpdatedAt
        )
    }

    fun toEntity(): CoreMapsJobCardDataWithAllAttribute {
        val coreMapEntity = JobCardCoreMapsEntity(
            id,
            jobCoreMapsCardsId,
            coreMap1,
            coreMap2,
            coreMap3,
            coreMap4,
            coreMapsActiveStatus,
            coreMapsCreatedAt,
            coreMapsUpdatedAt
        )

        return CoreMapsJobCardDataWithAllAttribute(coreMapEntity, notes.toEntity())
    }


}

fun CoreMapsJobCardDataWithAllAttribute.fromEntity(): CoreMapsJobCardData {
    return CoreMapsJobCardData(
        coreMapsJobCardEntity.id,
        coreMapsJobCardEntity.job_core_maps_cards_id,
        coreMapsJobCardEntity.core_map_1,
        coreMapsJobCardEntity.core_map_2,
        coreMapsJobCardEntity.core_map_3,
        coreMapsJobCardEntity.core_map_4,
        coreMapsJobCardEntity.active_status,
        coreMapsJobCardEntity.created_at,
        coreMapsJobCardEntity.updated_at,
        notesDataJobCardEntity.fromEntity()

    )
}


data class NotesDataJobCardData(
    @SerializedName("id") val id: String,
    @SerializedName("job_core_maps_cards_core_maps_id") val jobCoreMapsCardsCoreMapsId: String,
    @SerializedName("notes_1") var notes1: String,
    @SerializedName("notes_2") var notes2: String,
    @SerializedName("notes_3") var notes3: String,
    @SerializedName("notes_4") var notes4: String,
    @SerializedName("active_status") val notesActiveStatus: String,
    @SerializedName("created_at") val notesCreatedAt: String,
    @SerializedName("updated_at") val notesUpdatedAt: String
) {
    fun toEntity(): JobCardNotesDataEntity {
        return JobCardNotesDataEntity(
            id,
            jobCoreMapsCardsCoreMapsId,
            notes1,
            notes2,
            notes3,
            notes4,
            notesActiveStatus,
            notesCreatedAt,
            notesUpdatedAt
        )
    }

}

fun JobCardNotesDataEntity.fromEntity(): NotesDataJobCardData {
    return NotesDataJobCardData(
        id,
        job_core_maps_cards_core_maps_id,
        notes_1,
        notes_2,
        notes_3,
        notes_4,
        active_status,
        created_at,
        updated_at

    )
}

data class TasksDataJobCardData(
    @SerializedName("id") val id: String,
    @SerializedName("job_core_maps_cards_id") val jobCoreMapsCardsId: String,
    @SerializedName("shift_length") var shiftLength: String?,
    @SerializedName("detail_time") var detailTime: String?,
    @SerializedName("friday_project_time") var fridayProjectTime: String?,
    @SerializedName("routine_time_3c") var routineTime3c: String?,
    @SerializedName("routine_time_4c") var routineTime4c: String?,
    @SerializedName("active_status") val tasksActiveStatus: String,
    @SerializedName("created_at") val tasksCreatedAt: String,
    @SerializedName("updated_at") val tasksUpdatedAt: String
) {

    fun toEntity(): JobCardTaskEntity {
        return JobCardTaskEntity(
            id,
            jobCoreMapsCardsId,
            shiftLength,
            detailTime,
            fridayProjectTime,
            routineTime3c,
            routineTime4c,
            tasksActiveStatus,
            tasksCreatedAt,
            tasksUpdatedAt
        )
    }

    fun anyDetailsNull(): Boolean {
        return shiftLength.isNullOrBlank() || detailTime.isNullOrBlank() || fridayProjectTime.isNullOrBlank() || routineTime3c.isNullOrBlank() || routineTime4c.isNullOrBlank()
    }
}

fun JobCardTaskEntity.fromEntity(): TasksDataJobCardData {
    return TasksDataJobCardData(
        id,
        job_core_maps_cards_id,
        shift_length,
        detail_time,
        friday_project_time,
        routine_time_3c,
        routine_time_4c,
        active_status,
        created_at,
        updated_at
    )
}


data class SectionDataJobCardData(
    @SerializedName("id") val id: String?,
    @SerializedName("job_core_maps_cards_id") val jobCoreMapsCardsId: String,
    @SerializedName("table_header") var tableHeader: String,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("sort") var sort: Int,
    @SerializedName("lineItems") var lineItems: List<LineItemDataJobCardData>,
) {
    fun toEntity(): SectionDataWithAllAttributes {
        val section = JobCardSectionDataEntity(
            id ?: PegDeskApp.getLocalID(),
            jobCoreMapsCardsId,
            tableHeader,
            activeStatus,
            createdAt,
            updatedAt,
            sort
        )

        return SectionDataWithAllAttributes(section, lineItems.map { it.toEntity(section.id) })
    }

    fun isValid(): String? {
        // Add your validation logic here
        if (lineItems.get(0).time.isNullOrBlank()) {
            return "Please select Time"
        }
        return null // Change this according to your validation logic
    }
}

fun SectionDataWithAllAttributes.fromEntity(): SectionDataJobCardData {
    return SectionDataJobCardData(
        sectionDataJobCardEntity.id,
        sectionDataJobCardEntity.job_core_maps_cards_id,
        sectionDataJobCardEntity.table_header,
        sectionDataJobCardEntity.active_status,
        sectionDataJobCardEntity.created_at,
        sectionDataJobCardEntity.updated_at,
        sectionDataJobCardEntity.sort,
        lineItemJobCardEntity.map { it.fromEntity() }
    )
}


data class LineItemDataJobCardData(
    @SerializedName("id") val id: String?,
    @SerializedName("job_core_maps_cards_sections_id") val jobCoreMapsCardsSectionsId: String?,
    @SerializedName("time") val time: String,
    @SerializedName("notes") val notes: String,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("sort") val sort: Int
) {
    fun toEntity(sectionId: String): JobCardLineItemEntity {
        return JobCardLineItemEntity(
            id ?: PegDeskApp.getLocalID(),
            jobCoreMapsCardsSectionsId ?: sectionId,
            time,
            notes, activeStatus, createdAt, updatedAt, sort

        )
    }

}


fun JobCardLineItemEntity.fromEntity(): LineItemDataJobCardData {
    return LineItemDataJobCardData(
        id,
        job_core_maps_cards_sections_id,
        time,
        notes,
        active_status,
        created_at,
        updated_at,
        sort
    )
}


fun JobCardListWithAllAttribute.fromEntity(): JobCardData {
    return JobCardData(
        jobCardEntity.id,
        jobCardEntity.user_id,
        jobCardEntity.type,
        jobCardEntity.version_date,
        jobCardEntity.by,
        jobCardEntity.account_id,
        jobCardEntity.location,
        jobCardEntity.team,
        jobCardEntity.shift_hours,
        jobCardEntity.start_time,
        jobCardEntity.finish_time,
        jobCardEntity.active_status,
        jobCardEntity.created_at,
        jobCardEntity.updated_at,
        userJobCardEntity?.fromEntityToUserItem(),
        ArrayList(sectionDataJobCardListWithAllAttribute.map { it.fromEntity() }),
        accountEntity?.fromEntity(),
        coreMapsJobCardDataWithAllAttribute?.fromEntity(),
        taskJobCardEntity?.fromEntity()

    )
}


data class CreateJobCardData(
    @SerializedName("type") var type: String? = null,
    @SerializedName("version_date") var versionDate: String? = null,
    @SerializedName("by") var by: String? = null,
    @SerializedName("account_id") var accountId: String? = null,
    @SerializedName("location") var location: String? = null,
    @SerializedName("team") var team: String? = null,
    @SerializedName("shift_hours") var shiftHours: String? = null,
    @SerializedName("start_time") var startTime: String? = null,
    @SerializedName("finish_time") var finishTime: String? = null,
    @SerializedName("sections") var sectionData: List<CreateSectionDataJobCardData> = arrayListOf(),
    @SerializedName("coreMaps") var coreMaps: CreateCoreMapsJobCardData? = CreateCoreMapsJobCardData(),
    @SerializedName("tasks") var tasks: CreateTasksDataJobCardData? = CreateTasksDataJobCardData(),
) {
    fun validateFields(context: Context): String? {
        if (type.isNullOrBlank()) {
            return context.getString(R.string.select_type)
        } else if (versionDate.isNullOrBlank()) {
            return context.getString(R.string.select_ver)
        } else if (by.isNullOrBlank()) {
            return context.getString(R.string.select_by)
        } else if (accountId.isNullOrBlank()) {
            return context.getString(R.string.select_facility)
        } else if (location.isNullOrBlank()) {
            return context.getString(R.string.select_locations)
        } else if (shiftHours.isNullOrEmpty()) {
            return context.getString(R.string.select_shift_hours)
        } else if (shiftHours!!.toInt() > 24) {
            return "Hours must be between one to twenty four"
        } else if (team.isNullOrBlank()) {
            return context.getString(R.string.select_team)
        } else if (startTime.isNullOrBlank()) {
            return context.getString(R.string.select_start_time)
        } else if (finishTime.isNullOrBlank()) {
            return context.getString(R.string.select_finish_time)
        } else if (coreMaps?.coreMap1.isNullOrBlank()) {
            return context.getString(R.string.select_coreMap1)
        } else if (coreMaps?.coreMap2.isNullOrBlank()) {
            return context.getString(R.string.select_coreMap2)
        } else if (coreMaps?.coreMap3.isNullOrBlank()) {
            return context.getString(R.string.select_coreMap3)
        } else if (coreMaps?.coreMap4.isNullOrBlank()) {
            return context.getString(R.string.select_coreMap4)
        } else if (coreMaps?.notes?.notes1.isNullOrBlank()) {
            return context.getString(R.string.select_notes1)
        } else if (coreMaps?.notes?.notes2.isNullOrBlank()) {
            return context.getString(R.string.select_notes2)
        } else if (coreMaps?.notes?.notes3.isNullOrBlank()) {
            return context.getString(R.string.select_notes3)
        } else if (coreMaps?.notes?.notes4.isNullOrBlank()) {
            return context.getString(R.string.select_notes4)
        } else {
            if(type != "Utility"){
                if (tasks?.shiftLength.isNullOrBlank()) {
                    return context.getString(R.string.select_shift_length_min)
                } else if (tasks?.detailTime.isNullOrBlank()) {
                    return context.getString(R.string.select_mon_thu)
                } else if (tasks?.fridayProjectTime.isNullOrBlank()) {
                    return context.getString(R.string.select_friday_time)
                } else if (tasks?.routineTime3c.isNullOrBlank()) {
                    return context.getString(R.string.select_routine_time)
                } else if (tasks?.routineTime4c.isNullOrBlank()) {
                    return context.getString(R.string.select_routine_time_4)
                }
            }
            val startCal = DateHelper.convertServerTimeToCalendar(startTime!!)
            val endCal = DateHelper.convertServerTimeToCalendar(finishTime!!)
            if (startCal == null || endCal == null || startCal.after(endCal)) {
                return "Start Time should be before finish time"
            } else {
                return null
            }
        }

    }
    fun validateSectionData(): String {
        return if (sectionData?.size == 5/* && sectionData.all { it.isValid() == null }*/) {
            "" // Return message indicating success
        } else {
          /*  val invalidSections = sectionData?.filter { it.isValid() != null }
            val errorMessage = invalidSections?.joinToString(separator = "\n") { "${it.isValid()}" }*/
            "Please Setup All Days" // Return message indicating failure with specific error messages
        }
    }

    fun toUploadJson(): JsonObject {
        val arrArray = ArrayList<CreateJobCardData>()
        arrArray.add(this)
        val gson = Gson()
        val json =
            gson.toJson(DataWrapper(data = arrArray))
        return gson.fromJson(json, JsonObject::class.java)
    }

    data class DataWrapper(
        val data: List<CreateJobCardData>
    )

    fun toEntity(userId: String?): JobCardListWithAllAttribute {
        val jobCardEntityId = PegDeskApp.getLocalID()
        val jobCardEntity = JobCardEntity(
            jobCardEntityId,
            userId,
            type!!,
            versionDate!!,
            by!!,
            accountId!!,
            location!!,
            team!!,
            shiftHours!!,
            startTime!!,
            finishTime!!,
            "active",
            Date().convertDateToUtcTZFormat(),
            Date().convertDateToUtcTZFormat(),
            false
        )

        val sectionsList = sectionData.map { it.toEntity(jobCardEntityId) }
        return JobCardListWithAllAttribute(
            jobCardEntity,
            null,
            sectionsList,
            null,
            coreMaps?.toEntity(jobCardEntityId),
            tasks?.toEntity(jobCardEntityId)
        )
    }
}


data class CreateCoreMapsJobCardData(
    @SerializedName("core_map_1") var coreMap1: String? = null,
    @SerializedName("core_map_2") var coreMap2: String? = null,
    @SerializedName("core_map_3") var coreMap3: String? = null,
    @SerializedName("core_map_4") var coreMap4: String? = null,
    @SerializedName("notes") var notes: CreateNotesDataJobCardData = CreateNotesDataJobCardData(),
) {
    fun toEntity(jobCoreMapsCardsId: String): CoreMapsJobCardDataWithAllAttribute {
        val mapEntityId = PegDeskApp.getLocalID()
        val coreMapEntity = JobCardCoreMapsEntity(
            mapEntityId,
            jobCoreMapsCardsId,
            coreMap1!!,
            coreMap2!!,
            coreMap3!!,
            coreMap4!!,
            "active",
            Date().convertDateToUtcTZFormat(),
            Date().convertDateToUtcTZFormat()
        )

        return CoreMapsJobCardDataWithAllAttribute(coreMapEntity, notes.toEntity(mapEntityId))
    }
}


data class CreateNotesDataJobCardData(
    @SerializedName("notes_1") var notes1: String? = null,
    @SerializedName("notes_2") var notes2: String? = null,
    @SerializedName("notes_3") var notes3: String? = null,
    @SerializedName("notes_4") var notes4: String? = null,
) {
    fun toEntity(jobCoreMapsCardsCoreMapsId: String): JobCardNotesDataEntity {
        return JobCardNotesDataEntity(
            PegDeskApp.getLocalID(),
            jobCoreMapsCardsCoreMapsId,
            notes1!!,
            notes2!!,
            notes3!!,
            notes4!!,
            "active",
            Date().convertDateToUtcTZFormat(),
            Date().convertDateToUtcTZFormat()
        )
    }
}


data class CreateTasksDataJobCardData(
    @SerializedName("shift_length") var shiftLength: String? = null,
    @SerializedName("detail_time") var detailTime: String? = null,
    @SerializedName("friday_project_time") var fridayProjectTime: String? = null,
    @SerializedName("routine_time_3c") var routineTime3c: String? = null,
    @SerializedName("routine_time_4c") var routineTime4c: String? = null,
) {
    fun toEntity(jobCoreMapsCardsId: String): JobCardTaskEntity {
        return JobCardTaskEntity(
            PegDeskApp.getLocalID(),
            jobCoreMapsCardsId,
            shiftLength,
            detailTime,
            fridayProjectTime,
            routineTime3c,
            routineTime4c,
            "active",
            Date().convertDateToUtcTZFormat(),
            Date().convertDateToUtcTZFormat()
        )
    }
}


data class CreateSectionDataJobCardData(
    @SerializedName("table_header") var tableHeader: String? = null,
    @SerializedName("sort") var sort: Int? = null,
    @SerializedName("lineItems") var lineItems: List<CreateLineItemDataJobCardData> = arrayListOf(),
) : Serializable {
    fun toEntity(jobCoreMapsCardsId: String): SectionDataWithAllAttributes {
        val section = JobCardSectionDataEntity(
            PegDeskApp.getLocalID(),
            jobCoreMapsCardsId,
            tableHeader!!,
            "active",
            Date().convertDateToUtcTZFormat(),
            Date().convertDateToUtcTZFormat(),
            sort!!
        )

        return SectionDataWithAllAttributes(section, lineItems.map { it.toEntity(section.id) })
    }
    fun isValid(): String? {
        // Add your validation logic here
        if (lineItems.size<5) {
            return "Please Enter SetUp Days"
        }
        return "" // Change this according to your validation logic
    }

}

data class CreateLineItemDataJobCardData(
    @SerializedName("time") var time: String? = null,
    @SerializedName("notes") var notes: String? = null,
    @SerializedName("sort") var sort: Int? = null
) : Serializable {
    fun toEntity(jobCoreMapsCardsSectionsId: String): JobCardLineItemEntity {
        return JobCardLineItemEntity(
            PegDeskApp.getLocalID(),
            jobCoreMapsCardsSectionsId,
            time!!,
            notes!!, "active",
            Date().convertDateToUtcTZFormat(),
            Date().convertDateToUtcTZFormat(), sort!!

        )
    }

}


fun CoreMapsJobCardDataWithAllAttribute.fromEntityToCreateRequest(): CreateCoreMapsJobCardData {
    return CreateCoreMapsJobCardData(
        coreMapsJobCardEntity.core_map_1,
        coreMapsJobCardEntity.core_map_2,
        coreMapsJobCardEntity.core_map_3,
        coreMapsJobCardEntity.core_map_4,
        notesDataJobCardEntity.fromEntityToCreateRequest()

    )
}

fun JobCardNotesDataEntity.fromEntityToCreateRequest(): CreateNotesDataJobCardData {
    return CreateNotesDataJobCardData(
        notes_1,
        notes_2,
        notes_3,
        notes_4

    )
}

fun JobCardTaskEntity.fromEntityToCreateRequest(): CreateTasksDataJobCardData {
    return CreateTasksDataJobCardData(
        shift_length,
        detail_time,
        friday_project_time,
        routine_time_3c,
        routine_time_4c
    )
}


fun SectionDataWithAllAttributes.fromEntityToCreateRequest(): CreateSectionDataJobCardData {
    return CreateSectionDataJobCardData(
        sectionDataJobCardEntity.table_header,
        sectionDataJobCardEntity.sort,
        lineItemJobCardEntity.map { it.fromEntityToCreateRequest() }
    )
}

fun JobCardLineItemEntity.fromEntityToCreateRequest(): CreateLineItemDataJobCardData {
    return CreateLineItemDataJobCardData(
        time,
        notes,
        sort
    )
}


fun JobCardListWithAllAttribute.fromEntityToCreateRequest(): CreateJobCardData {
    return CreateJobCardData(
        jobCardEntity.type,
        jobCardEntity.version_date,
        jobCardEntity.by,
        jobCardEntity.account_id,
        jobCardEntity.location,
        jobCardEntity.team,
        jobCardEntity.shift_hours,
        jobCardEntity.start_time,
        jobCardEntity.finish_time,
        sectionDataJobCardListWithAllAttribute.map { it.fromEntityToCreateRequest() },
        coreMapsJobCardDataWithAllAttribute?.fromEntityToCreateRequest(),
        taskJobCardEntity?.fromEntityToCreateRequest()

    )
}




