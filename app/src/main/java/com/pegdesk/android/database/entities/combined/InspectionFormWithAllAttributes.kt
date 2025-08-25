package com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.pegdesk.android.database.entities.*
import com.pegdesk.android.database.entities.crossref.InspectionFormAccountInfoCrossRef

data class InspectionFormWithAllAttributes(
    @Embedded
    val inspection: InspectionFormEntity?,
    @Relation(
        parentColumn = "form_id",
        entityColumn = "account_info_id",
        associateBy = Junction(InspectionFormAccountInfoCrossRef::class)
    )
    val accounts: List<AccountInfoEntity>?,
    @Relation(
        entity = SectionAttributeEntity::class,
        parentColumn = "form_id",
        entityColumn = "inspection_form_id",
    )
    val sections: List<SectionWithLineAttributes>?,
    @Relation(
        parentColumn = "category_id",
        entityColumn = "id"
    )
    val category: CategoryEntity?,


)
