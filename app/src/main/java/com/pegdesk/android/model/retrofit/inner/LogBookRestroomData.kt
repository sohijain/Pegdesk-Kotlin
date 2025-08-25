package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.convertDateToTZFormat
import com.pegdesk.android.convertToUtcTzFormat
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.LogBookRestroomCommentEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.LogBookRestroomEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.LogBookRestroomLineItemEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.LogBookRestroomSectionEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.LogBookRestroomShiftEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.LogBookRestroomSectionWithLineItems
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.LogBookRestroomShiftWithEmployee
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.LogBookRestroomWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.model.response.UserData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.fromEntityToUserData
import com.pegdesk.android.views.formsFlow.CreateRestroomPorteringFrequencyLogMenAndWomen
import java.util.Date

data class LogBookRestroomData(
    @SerializedName("id") val id: String,
    @SerializedName("user_id") val userId: String?,
    @SerializedName("day_date") val dayDate: String,
    @SerializedName("restroom") val restroom: String,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("shift_hours") val shiftHours: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("user") val user: UserData?,
    @SerializedName("section") val section: SectionRestroom,
    @SerializedName("comments") val comments: CommentsRestroom,
    @SerializedName("shifts") val shifts: List<ShiftRestroom>
) {
    fun toEntity(isSync: Boolean): LogBookRestroomEntity {
        return LogBookRestroomEntity(
            id, userId, dayDate, restroom, activeStatus, shiftHours,
            createdAt,
            updatedAt,
            isSync
        )
    }

    fun individualItemToJsonObject(): JsonObject {
        val itemObject = JsonObject()
        itemObject.addProperty("id", id)
        itemObject.addProperty("user_id", userId)
        itemObject.addProperty("restroom", restroom)
        itemObject.addProperty("day_date", dayDate)
        itemObject.addProperty("shift_hours", shiftHours)

        val shiftsArray = JsonArray()
        for (shift in shifts) {
            val shiftObject = JsonObject()
            shiftObject.addProperty("id", shift.id)
            shiftObject.addProperty("restroom_portering_id", shift.restroomPorteringId)
            shiftObject.addProperty("on_time", shift.onTime)
            shiftObject.addProperty("break_1_time", shift.break1Time)
            shiftObject.addProperty("lunch_time", shift.lunchTime)
            shiftObject.addProperty("sort", shift.sort)
            shiftObject.addProperty("break_2_time", shift.break2Time)
            shiftObject.addProperty("off_time", shift.offTime)
            shiftObject.addProperty("supervisor_id", shift.supervisorId)
            shiftObject.addProperty("employee_signature", shift.employeeSignatureUrl)
            // Replace "shift_property" with the actual property name for each shift
            // Add other shift properties as needed
            shiftsArray.add(shiftObject)
        }
        itemObject.add("shifts", shiftsArray)

        itemObject.add(
            "section", section.individualItemToJsonObject()
        ) // Assuming Section has a toJsonObject() function
        itemObject.add(
            "comments", comments.individualItemToJsonObject()
        ) // Assuming Comments has a toJsonObject() function

        return itemObject
    }
}

data class SectionRestroom(
    @SerializedName("id") val id: String,
    @SerializedName("restroom_portering_id") val restroomPorteringId: String,
    @SerializedName("in_time") val inTime: String,
    @SerializedName("out_time") val outTime: String,
    @SerializedName("restroom_condition") val restroomCondition: String,
    @SerializedName("next_restroom") val nextRestroom: String,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("initial") val initialUrl: String?,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("lineItems") val lineItems: List<LineItemRestroom>
) {
    fun toEntity(isSync: Boolean): LogBookRestroomSectionEntity {
        return LogBookRestroomSectionEntity(
            id, restroomPorteringId, inTime, outTime,
            restroomCondition,
            nextRestroom,
            activeStatus,
            initialUrl,
            createdAt,
            updatedAt,
            isSync
        )
    }

    fun individualItemToJsonObject(): JsonObject {
        val itemObject = JsonObject()
        itemObject.addProperty("id", id)
        itemObject.addProperty("restroom_portering_id", restroomPorteringId)
        itemObject.addProperty("in_time", inTime)
        itemObject.addProperty("out_time", outTime)
        itemObject.addProperty("restroom_condition", restroomCondition)
        itemObject.addProperty("next_restroom", nextRestroom)
        itemObject.addProperty("initial", initialUrl)
        val lineItemArray = JsonArray()
        for (lineItem in lineItems) {
            val lineObject = JsonObject()
            lineObject.addProperty("id", lineItem.id)
            lineObject.addProperty("name", lineItem.name)
            lineObject.addProperty("sort", lineItem.sort)
            lineObject.addProperty("is_checked", lineItem.isChecked)
            lineItemArray.add(lineObject)
        }
        itemObject.add("lineItems", lineItemArray)

        return itemObject
    }
}

data class LineItemRestroom(
    @SerializedName("id") val id: String,
    @SerializedName("restroom_portering_section_id") val restroomPorteringSectionId: String,
    @SerializedName("name") val name: String,
    @SerializedName("is_checked") var isChecked: Boolean,
    @SerializedName("sort") val sort: Int,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String
) {
    fun toEntity(isSync: Boolean): LogBookRestroomLineItemEntity {
        return LogBookRestroomLineItemEntity(
            id, restroomPorteringSectionId, name,
            isChecked, sort, activeStatus, createdAt, updatedAt,
            isSync
        )
    }
}


data class CommentsRestroom(
    @SerializedName("id") val id: String,
    @SerializedName("restroom_portering_id") val restroomPorteringId: String,
    @SerializedName("comments") val comments: String,
    @SerializedName("measure_taken") val measureTaken: String,
    @SerializedName("restroom") val restroom: String,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("discrepancies") val discrepancies: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String
) {
    fun toEntity(isSync: Boolean): LogBookRestroomCommentEntity {
        return LogBookRestroomCommentEntity(
            id,
            restroomPorteringId,
            comments,
            measureTaken,
            restroom,
            activeStatus,
            discrepancies,
            createdAt,
            updatedAt,
            isSync
        )
    }

    fun individualItemToJsonObject(): JsonObject {
        val itemObject = JsonObject()
        itemObject.addProperty("id", id)
        itemObject.addProperty("restroom_portering_id", restroomPorteringId)
        itemObject.addProperty("comments", comments)
        itemObject.addProperty("measure_taken", measureTaken)
        itemObject.addProperty("restroom", restroom)
        itemObject.addProperty("discrepancies", discrepancies)
        return itemObject
    }
}

data class ShiftRestroom(
    @SerializedName("id") val id: String,
    @SerializedName("restroom_portering_id") val restroomPorteringId: String,
    @SerializedName("supervisor_id") val supervisorId: String,
    @SerializedName("employee_signature") val employeeSignatureUrl: String?,
    @SerializedName("on_time") val onTime: String,
    @SerializedName("break_1_time") val break1Time: String,
    @SerializedName("lunch_time") val lunchTime: String,
    @SerializedName("sort") val sort: Int,
    @SerializedName("break_2_time") val break2Time: String,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("off_time") val offTime: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("employee") val employee: UserData?

) {
    fun toEntity(isSync: Boolean): LogBookRestroomShiftEntity {
        return LogBookRestroomShiftEntity(
            id,
            restroomPorteringId,
            supervisorId,
            employeeSignatureUrl,
            onTime,
            break1Time,
            lunchTime,
            sort,
            break2Time,
            activeStatus,
            offTime,
            createdAt,
            updatedAt,
            isSync
        )
    }
}

fun LogBookRestroomWithAllAttributes.fromEntity(): LogBookRestroomData {
    return LogBookRestroomData(
        logBookRestroom.id,
        logBookRestroom.user_id,
        logBookRestroom.day_date,
        logBookRestroom.restroom,
        logBookRestroom.active_status,
        logBookRestroom.shift_hours,
        logBookRestroom.created_at,
        logBookRestroom.updated_at,
        user?.fromEntityToUserData(),
        section.fromEntity(),
        comment.fromEntity(),
        shifts.map { it.fromEntity() })
}

fun LogBookRestroomSectionWithLineItems.fromEntity(): SectionRestroom {
    return SectionRestroom(
        logBookSection.id,
        logBookSection.restroom_portering_id,
        logBookSection.in_time,
        logBookSection.out_time,
        logBookSection.restroom_condition,
        logBookSection.next_restroom,
        logBookSection.active_status,
        logBookSection.initial_url,
        logBookSection.created_at,
        logBookSection.updated_at,
        lineItems.map { it.fromEntity() })
}

fun LogBookRestroomLineItemEntity.fromEntity(): LineItemRestroom {
    return LineItemRestroom(
        id,
        restroom_portering_section_id,
        name,
        is_checked,
        sort,
        active_status,
        created_at,
        updated_at
    )
}

fun LogBookRestroomCommentEntity.fromEntity(): CommentsRestroom {
    return CommentsRestroom(
        id,
        restroom_portering_id,
        comments,
        measure_taken,
        restroom,
        active_status,
        discrepancies,
        created_at,
        updated_at
    )
}

fun LogBookRestroomShiftWithEmployee.fromEntity(): ShiftRestroom {
    return ShiftRestroom(
        logBookShift.id,
        logBookShift.restroom_portering_id,
        logBookShift.supervisor_id,
        logBookShift.employee_signature_url,
        logBookShift.on_time,
        logBookShift.break_1_time,
        logBookShift.lunch_time,
        logBookShift.sort,
        logBookShift.break_2_time,
        logBookShift.active_status,
        logBookShift.off_time,
        logBookShift.created_at,
        logBookShift.updated_at,
        employee?.fromEntityToUserData()
    )
}

//For create LogBookRestroom data
data class CreateRestroomRequestData(
    val restroom: String,
    val day_date: String,
    val shift_hours: String,
    val shifts: List<CreateRestroomShiftRequestData>,
    val section: CreateRestroomSectionRequestData,
    val comments: CreateRestroomCommentRequestData
) {

    fun individualItemToJsonObject(): JsonObject {
        val itemObject = JsonObject()
        itemObject.addProperty("restroom", restroom)
        itemObject.addProperty("day_date", day_date)
        itemObject.addProperty("shift_hours", shift_hours)

        val shiftsArray = JsonArray()
        for (shift in shifts) {
            val shiftObject = JsonObject()
            shiftObject.addProperty("employee_signature", shift.employee_signature)
            shiftObject.addProperty("on_time", shift.on_time)
            shiftObject.addProperty("break_1_time", shift.break_1_time)
            shiftObject.addProperty("lunch_time", shift.lunch_time)
            shiftObject.addProperty("sort", shift.sort)
            shiftObject.addProperty("break_2_time", shift.break_2_time)
            shiftObject.addProperty("off_time", shift.off_time)
            shiftObject.addProperty("supervisor_id", shift.supervisor_id)
            // Replace "shift_property" with the actual property name for each shift
            // Add other shift properties as needed
            shiftsArray.add(shiftObject)
        }
        itemObject.add("shifts", shiftsArray)

        itemObject.add(
            "section", section.individualItemToJsonObject()
        ) // Assuming Section has a toJsonObject() function
        itemObject.add(
            "comments", comments.individualItemToJsonObject()
        ) // Assuming Comments has a toJsonObject() function

        return itemObject
    }

    fun toEntity(): LogBookRestroomWithAllAttributes {
        val entity =  LogBookRestroomEntity(
            PegDeskApp.getLocalID(), null, day_date, restroom, "active", shift_hours,
            Date().convertToUtcTzFormat(), Date().convertToUtcTzFormat(), false
        )

        val commentEntity = LogBookRestroomCommentEntity(PegDeskApp.getLocalID(), entity.id, comments.comments, comments.measure_taken, comments.restroom, "active", comments.discrepancies, Date().convertToUtcTzFormat(), Date().convertToUtcTzFormat(), false)

        val shiftEntities = shifts.map {
            LogBookRestroomShiftWithEmployee(LogBookRestroomShiftEntity(PegDeskApp.getLocalID(), entity.id,
                it.supervisor_id,it.employee_signature,it.on_time,it.break_1_time,it.lunch_time,it.sort,it.break_2_time,"active",it.off_time,Date().convertToUtcTzFormat(),Date().convertToUtcTzFormat(), false),null)
        }

        val sectionAloneEntity = LogBookRestroomSectionEntity(
            PegDeskApp.getLocalID(), entity.id,
            section.in_time,section.out_time,section.restroom_condition,section.next_restroom,
            "active",section.initial,Date().convertToUtcTzFormat(),Date().convertToUtcTzFormat(),false
        )

        val sectionEntities = LogBookRestroomSectionWithLineItems(sectionAloneEntity,section.lineItems.map {
            LogBookRestroomLineItemEntity(PegDeskApp.getLocalID(),sectionAloneEntity.id, it.name,it.is_checked,it.sort,"active",Date().toString(), Date().toString(),false)
        })

        return LogBookRestroomWithAllAttributes(entity,null,commentEntity,shiftEntities,sectionEntities)
    }

}

data class CreateRestroomShiftRequestData(
    val employee_signature: String?,
    val on_time: String,
    val break_1_time: String,
    val lunch_time: String,
    val sort: Int,
    val break_2_time: String,
    val off_time: String,
    val supervisor_id: String,
    val employee_id: String
) {
    fun toEntity(restroom_portering_id: String): LogBookRestroomShiftEntity {
        val localId = PegDeskApp.getLocalID()
        return LogBookRestroomShiftEntity(
            localId,
            restroom_portering_id,
            supervisor_id,
            employee_signature,
            on_time,
            break_1_time,
            lunch_time,
            sort,
            break_2_time,
            "active",
            off_time,
            Date().convertToUtcTzFormat(),
            Date().convertToUtcTzFormat(),
            false
        )
    }
}


data class CreateRestroomLineItemRequestData(
    val name: String, val sort: Int, var is_checked: Boolean
) {
    fun toEntity(restroom_portering_section_id: String): LogBookRestroomLineItemEntity {
        val localId = PegDeskApp.getLocalID()
        return LogBookRestroomLineItemEntity(
            localId,
            restroom_portering_section_id,
            name,
            is_checked,
            sort,
            "active",
            Date().convertToUtcTzFormat(),
            Date().convertToUtcTzFormat(),
            false
        )
    }
}

data class CreateRestroomSectionRequestData(
    val in_time: String,
    val out_time: String,
    val restroom_condition: String,
    val next_restroom: String,
    val initial: String?,
    val lineItems: List<CreateRestroomLineItemRequestData>
) {
    fun individualItemToJsonObject(): JsonObject {
        val itemObject = JsonObject()
        itemObject.addProperty("in_time", in_time)
        itemObject.addProperty("out_time", out_time)
        itemObject.addProperty("restroom_condition", restroom_condition)
        itemObject.addProperty("next_restroom", next_restroom)
        itemObject.addProperty("initial", initial)
        val lineItemArray = JsonArray()
        for (lineItem in lineItems) {
            val lineObject = JsonObject()
            lineObject.addProperty("name", lineItem.name)
            lineObject.addProperty("sort", lineItem.sort)
            lineObject.addProperty("is_checked", lineItem.is_checked)
            lineItemArray.add(lineObject)
        }
        itemObject.add("lineItems", lineItemArray)

        return itemObject
    }

    fun toEntity(restroom_portering_id: String): LogBookRestroomSectionEntity {
        val localId = PegDeskApp.getLocalID()
        return LogBookRestroomSectionEntity(
            localId,
            restroom_portering_id,
            in_time,
            out_time,
            restroom_condition,
            next_restroom,
            "active",
            initial,
            Date().convertToUtcTzFormat(), Date().convertToUtcTzFormat(),
            false
        )
    }
}

data class CreateRestroomCommentRequestData(
    val comments: String,
    val measure_taken: String,
    val restroom: String,
    val discrepancies: String
) {
    fun individualItemToJsonObject(): JsonObject {
        val itemObject = JsonObject()
        itemObject.addProperty("comments", comments)
        itemObject.addProperty("measure_taken", measure_taken)
        itemObject.addProperty("restroom", restroom)
        itemObject.addProperty("discrepancies", discrepancies)
        return itemObject
    }

    fun toEntity(restroom_portering_id: String): LogBookRestroomCommentEntity {
        val localId = PegDeskApp.getLocalID()
        return LogBookRestroomCommentEntity(
            localId,
            restroom_portering_id,
            comments,
            measure_taken,
            restroom,
            "active",
            discrepancies,
            Date().convertToUtcTzFormat(),
            Date().convertToUtcTzFormat(),
            false
        )
    }
}

fun LogBookRestroomWithAllAttributes.fromEntityToCreateRequest(): CreateRestroomRequestData {
    return CreateRestroomRequestData(
        logBookRestroom.restroom,
        logBookRestroom.day_date,
        logBookRestroom.shift_hours,
        shifts.map { it.fromEntityToCreateRequest() },
        section.fromEntityToCreateRequest(),
        comment.fromEntityToCreateRequest()

        )
}

fun LogBookRestroomShiftWithEmployee.fromEntityToCreateRequest(): CreateRestroomShiftRequestData {
    return CreateRestroomShiftRequestData(logBookShift.employee_signature_url,logBookShift.on_time,logBookShift.break_1_time,
        logBookShift.lunch_time,logBookShift.sort,logBookShift.break_2_time,logBookShift.off_time,logBookShift.supervisor_id,logBookShift.employee_signature_url!!)
}

fun LogBookRestroomCommentEntity.fromEntityToCreateRequest() : CreateRestroomCommentRequestData{
    return CreateRestroomCommentRequestData(comments,measure_taken,restroom,discrepancies)
}

fun LogBookRestroomSectionWithLineItems.fromEntityToCreateRequest() : CreateRestroomSectionRequestData{
    return CreateRestroomSectionRequestData(logBookSection.in_time,logBookSection.out_time,logBookSection.restroom_condition,
        logBookSection.next_restroom,logBookSection.initial_url, lineItems.map { it.fromEntityToCreateRequest() })
}

fun LogBookRestroomLineItemEntity.fromEntityToCreateRequest() :CreateRestroomLineItemRequestData{
    return CreateRestroomLineItemRequestData(name,sort,is_checked)
}
