package com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.database.entities.UserEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.*

data class RequestFormWithAllAttributes(
    @Embedded val requestFormEntity: RequestFormEntity,
    @Relation(
        parentColumn = "user_id",
        entityColumn = "user_id",
    ) val user: UserEntity?,
    @Relation(
        parentColumn = "given_to_id",
        entityColumn = "user_id",
    ) val givenTo: UserEntity?,

    @Relation(
        parentColumn = "id",
        entityColumn = "request_form_id",
        entity = RequestFormSectionEntity::class
    )
    val section: RequestFormSectionsWithLineItems
)


data class RequestFormSectionsWithLineItems(
    @Embedded val sectonView: RequestFormSectionEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "request_form_sections_id",
    ) val lineItems: List<RequestFormLineItemEntity>,
)