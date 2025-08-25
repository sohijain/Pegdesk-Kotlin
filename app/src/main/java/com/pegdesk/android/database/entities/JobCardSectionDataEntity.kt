package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class JobCardSectionDataEntity(
    @PrimaryKey
    val id:String,
    val job_core_maps_cards_id: String,
    val table_header: String,
    val active_status: String,
    val created_at: String,
    val updated_at: String,
    val sort: Int,

)
