package com.pegdesk.android.database.entities

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.pegdesk.android.database.entities.embedded.EmbeddedPhotoUrl

@Entity
data class AttachmentEntity(

    @PrimaryKey
    val id:String,

    val quote_id:String?,

    val line_attribute_id:String?,

    var ticket_id:String?,

    var comment_id:String?,

    val local_image_uri:String?,

    var local_image_path:String?,

    @Embedded
    val photo_urls: EmbeddedPhotoUrl?,

)
