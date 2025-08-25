package com.pegdesk.android.database

import androidx.room.*
import com.pegdesk.android.database.entities.AttachmentEntity
import com.pegdesk.android.database.entities.embedded.EmbeddedPhotoUrl
import com.pegdesk.android.model.retrofit.inner.AttachmentsAttributesItem
import com.pegdesk.android.model.retrofit.inner.PhotoUrls
import java.io.Serializable

@Entity
data class InspectionEntity(
    @PrimaryKey
    val id: String,

    val account_id: String?,

    val child_inspection_form_id: String?,

    val timezone_config_id: String?,

    val is_private: Boolean?,

    val created_at: String?,

    val mode: String?,

    val score: Int?,

    val date_filter: Boolean?,

    val qqv_status: String?,

    val updated_at: String?,

    val feedback_status: Boolean?,

    val app_created_at: String?,

    val end_time: String?,

    val start_time: String?,

    val active_status: String?,

    val customer_status: Boolean?,

    val updated: Boolean?,

    var is_sync:Boolean,

    val inspected_by_id:String?,

    val start_location_id:String?,

    val end_location_id:String?,

    val platform:String?,

    val reviewNotes:String?,



)


