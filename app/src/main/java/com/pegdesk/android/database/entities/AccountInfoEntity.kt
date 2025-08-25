package com.pegdesk.android.database.entities

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.pegdesk.android.database.entities.embedded.EmbeddedPhotoUrl

@Entity
data class AccountInfoEntity(

    @PrimaryKey
    val account_info_id: String,

    val owner_user_id: String?,  // Nullable field

    val mode: String?,  // Nullable field

    val account_name: String?,  // Nullable field

    val account_number: String?,  // Nullable field

    val account_region: String?,  // Nullable field

    val account_location: String?,  // Nullable field

    val company_associated: Boolean?,  // Nullable field

    val branch: String?,  // Nullable field

    val name: String?,  // Nullable field

    val generic_url: String?,  // Nullable field

    val timezone: String?,  // Nullable field

    val active_status: String?,  // Nullable field

    @Embedded
    val photo_urls: EmbeddedPhotoUrl?  // Nullable embedded object
)
