package com.pegdesk.android.database.entities.embedded

import androidx.annotation.NonNull
import androidx.room.Embedded
import com.pegdesk.android.model.retrofit.inner.VideoUrl


data class EmbeddedPhotoUrl(
    @NonNull val medium: String?,
    @NonNull  val original: String?,
    @NonNull   val small: String?,

   /* @Embedded(prefix = "video_")
    val videoUrl: VideoUrl?
*/
)