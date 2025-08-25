package com.pegdesk.android.database.entities

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.pegdesk.android.database.entities.embedded.EmbeddedPhotoUrl

@Entity
data class UserEntity(

    @PrimaryKey
    val user_id: String,
    val mode: String?,

    val active_status: String? = null,
    val role: String? = null,
    val last_name: String? = null,
    val selected_mode: String? = null,
    val first_name: String? = null,
    val email: String? = null,
    val account_timezone: String? = null,

    @Embedded
    val photoUrls: EmbeddedPhotoUrl? = null // Embedded photo URLs
)
