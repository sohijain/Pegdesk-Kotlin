package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import androidx.room.ColumnInfo
import com.google.gson.annotations.SerializedName
import com.pegdesk.android.database.entities.embedded.EmbeddedPhotoUrl
import java.io.Serializable

data class PhotoPathsUrls(
    val medium: String?,
    val original: String?,
    val small: String?
   /* @SerializedName("video_url")
    val videoUrl: VideoUrl?,*/
):Serializable{
    fun toEmbedded(): EmbeddedPhotoUrl? {
        return EmbeddedPhotoUrl(medium,original,small)//videoUrl)
   }
}

fun EmbeddedPhotoUrl.fromEmbedded() :PhotoPathsUrls{
    return PhotoPathsUrls(medium,original,small)//videoUrl)
}

data class VideoUrl(
    @ColumnInfo(name ="medium")
    val medium: String,
    @ColumnInfo(name ="original")
    val original: String,
    @ColumnInfo(name ="small")
    val small: String
):Serializable