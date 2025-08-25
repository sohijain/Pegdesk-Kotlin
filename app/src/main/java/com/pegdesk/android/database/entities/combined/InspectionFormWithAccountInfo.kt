package com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.pegdesk.android.database.entities.AccountInfoEntity
import com.pegdesk.android.database.entities.InspectionFormEntity
import com.pegdesk.android.database.entities.crossref.InspectionFormAccountInfoCrossRef

data class InspectionFormWithAccountInfo (
    @Embedded
    val inspection: InspectionFormEntity,
    @Relation(
        parentColumn = "form_id",
        entityColumn = "account_info_id",
        associateBy = Junction(InspectionFormAccountInfoCrossRef::class)
    )
    val accounts: List<AccountInfoEntity>
    )