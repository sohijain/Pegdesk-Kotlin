package com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.pegdesk.android.database.entities.AccountInfoEntity
import com.pegdesk.android.database.entities.UserEntity
import com.pegdesk.android.database.entities.crossref.UserAccountInfoCrossRef

data class UserWithAccountInfo(
    @Embedded
    val user: UserEntity,
    @Relation(
        parentColumn = "user_id",
        entityColumn = "account_info_id",
        associateBy = Junction(UserAccountInfoCrossRef::class)
    )
    val accounts: List<AccountInfoEntity>
)
