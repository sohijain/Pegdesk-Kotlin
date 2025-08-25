package com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined

import androidx.room.Embedded
import androidx.room.Relation
import com.pegdesk.android.database.entities.UserEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.*

data class JobCardListWithAllAttribute(
    @Embedded
    val jobCardEntity: JobCardEntity,

    @Relation(
        parentColumn = "user_id",
        entityColumn = "user_id"
    )
    val userJobCardEntity: UserEntity?,

    @Relation(
        entity = JobCardSectionDataEntity::class,
        parentColumn = "id",
        entityColumn = "job_core_maps_cards_id"
    )
    val sectionDataJobCardListWithAllAttribute:List<SectionDataWithAllAttributes>,

    @Relation(
        parentColumn = "account_id",
        entityColumn = "id"
    )
    val accountEntity: AccountEntity? ,

    @Relation(
        entity = JobCardCoreMapsEntity::class,
        parentColumn = "id",
        entityColumn = "job_core_maps_cards_id"
    )
    val coreMapsJobCardDataWithAllAttribute: CoreMapsJobCardDataWithAllAttribute?,

   /* @Relation(
        parentColumn = "id",
        entityColumn = "jobCoreMapsCardsCoreMapsId"
    )

    val notesDataJobCardEntity: NotesDataJobCardEntity,
*/
    @Relation(
        parentColumn = "id",
        entityColumn = "job_core_maps_cards_id"
    )
    val taskJobCardEntity: JobCardTaskEntity?




)
