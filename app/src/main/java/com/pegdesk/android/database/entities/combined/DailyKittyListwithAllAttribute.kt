package com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.database.entities.UserEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.AccountDataEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.AccountEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.DailyKitLogSectionEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.DailyKittyEntity
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AccountData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.JobsData

data class DailyKittyListwithAllAttribute(

    @Embedded
    val dailyKittyEntity: DailyKittyEntity,

    @Relation(
        parentColumn = "user_id",
        entityColumn = "user_id"
    )
    val dailyKittyUserEntity: UserEntity?,

    @Relation(
        parentColumn = "account_id",
        entityColumn = "id"
    )
    val dailyKittyAccountsEntity: AccountEntity? ,

    @Relation(
       entity =DailyKitLogSectionEntity::class,
       parentColumn = "id",
       entityColumn = "daily_kit_log_id"

   )

  //  val dailyKittyAccountEntity: AccountEntity?,

    val dailyKitLogSectionwithAllAttributes: DailyKitLogSectionswithAllAttributes?
)
