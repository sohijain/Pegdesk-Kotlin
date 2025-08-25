package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.annotation.NonNull
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.pegdesk.android.database.entities.embedded.EmbeddedPhotoUrl


@Entity
data class CreatedByEntity(
    @PrimaryKey
    val id :String,

    val firstName :String,

    val lastName :String,
    val email :String,

    val accountTimeZone :String,

    @Embedded
    @NonNull val photo_urls: EmbeddedPhotoUrl?
    )
