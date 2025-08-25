package com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.pegdesk.android.database.entities.InspectionFormEntity
import com.pegdesk.android.database.entities.UserEntity
import com.pegdesk.android.database.entities.crossref.InspectionFormAccountInfoCrossRef
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.LogBookRestroomCommentEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.LogBookRestroomEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.LogBookRestroomLineItemEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.LogBookRestroomSectionEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.LogBookRestroomShiftEntity

data class LogBookRestroomWithAllAttributes(
    @Embedded val logBookRestroom: LogBookRestroomEntity,
    @Relation(
        parentColumn = "user_id",
        entityColumn = "user_id",
    ) val user: UserEntity?,
    @Relation(
        parentColumn = "id",
        entityColumn = "restroom_portering_id",
    ) val comment: LogBookRestroomCommentEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "restroom_portering_id",
        entity = LogBookRestroomShiftEntity::class
    ) val shifts: List<LogBookRestroomShiftWithEmployee>,

    @Relation(
        parentColumn = "id",
        entityColumn = "restroom_portering_id",
        entity = LogBookRestroomSectionEntity::class
    )
    val section: LogBookRestroomSectionWithLineItems
)


data class LogBookRestroomSectionWithLineItems(
    @Embedded val logBookSection: LogBookRestroomSectionEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "restroom_portering_section_id",
    ) val lineItems: List<LogBookRestroomLineItemEntity>,

    )

data class LogBookRestroomShiftWithEmployee(
    @Embedded val logBookShift: LogBookRestroomShiftEntity,
    @Relation(
        parentColumn = "employee_signature_url",
        entityColumn = "user_id",
    ) val employee: UserEntity?,

    )
