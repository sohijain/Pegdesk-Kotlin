package com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.database.entities.AccountInfoEntity
import com.pegdesk.android.database.entities.UserEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.*

data class BuildingProfileWithAllAttributes (

    @Embedded
    val buildingProfileEntity: BuildingProfileEntity,

    @Relation(
        parentColumn = "user_id",
        entityColumn = "user_id"
    )
    val user: UserEntity?,

    @Relation(
        parentColumn = "id",
        entityColumn = "building_profile_id"
    )
    val buildingProfileSurveyItemEntity: BuildingProfileSurveyItemEntity?,

    @Relation(
        parentColumn = "id",
        entityColumn = "building_profile_id"
    )
    val buildingProfileLineItemEntity: BuildingProfileLineItemEntity?,

    @Relation(
        parentColumn = "account_id",
        entityColumn = "id"
    )
    val buildingProfileAccountEntity: AccountEntity?,
    @Relation(
        entity = BuildingProfileSectionEntity::class,
        parentColumn = "id",
        entityColumn = "building_profile_id"
    )
    val sections: List<BuildingProfileSectionWithLineItems>

)