package com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.database.InspectionEntity
import com.pegdesk.android.database.entities.*

data class InspectionWithInspectionForm (
    @Embedded
    val inspection: InspectionEntity,
    @Relation(
        entity = InspectionFormEntity::class,
        parentColumn = "child_inspection_form_id",
        entityColumn = "form_id",
    )
    val inspectionForm: InspectionFormWithAllAttributes?,
    @Relation(
        parentColumn = "account_id",
        entityColumn = "account_info_id"
    )


    val accountInfo: AccountInfoEntity?,
    @Relation(
        parentColumn = "inspected_by_id",
        entityColumn = "id"
    )
    val inspectedBy: InspectedByEntity?,
    @Relation(
        parentColumn = "start_location_id",
        entityColumn = "id"
    )
    val startLocation: LocationEntity?,
    @Relation(
        parentColumn = "end_location_id",
        entityColumn = "id"
    )
    val endLocation: LocationEntity?,
    @Relation(
        entity= FeedbackEntity::class,
        parentColumn = "id",
        entityColumn = "inspection_id"
    )
    val feedback: FeedbackWithAnswer?,
    @Relation(parentColumn = "id", entityColumn = "line_attribute_id")
    val attachmentAttributes: List<AttachmentEntity>?,

    )
