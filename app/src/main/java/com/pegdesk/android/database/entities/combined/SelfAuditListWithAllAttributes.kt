package com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.database.entities.AccountInfoEntity
import com.pegdesk.android.database.entities.UserEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.*

data class SelfAuditListWithAllAttributes (

    @Embedded
    val selfAuditListEntity: SelfAuditListEntity,

    @Relation(
        parentColumn = "user_id",
        entityColumn = "user_id"
    )
    val submittedBy: UserEntity?,

    @Relation(
        parentColumn = "user_id",
        entityColumn = "user_id"
    )
    val user: UserEntity?,

    @Relation(
        parentColumn = "account_id",
        entityColumn = "id"
    )
    val account: AccountEntity?,

    @Relation(
        parentColumn = "customer_id",
        entityColumn = "id"
    )
    val customer: CompanyEntity?,

    @Relation(
        entity = SelfAuditAuditorSectionsListEntity::class,
        parentColumn = "id",
        entityColumn = "auditor_id"
    )
    val sections: List<SelfAuditSectionWithLineItems>

)