package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.retrofit.inner.PhotoUrls

data class PerformanceAuditGetOneDataClass(
    @SerializedName("id") val id: Int,
    @SerializedName("user_id") val userId: String,
    @SerializedName("last_step") val lastStep: Int?, // Made nullable
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("user") val user: UserOne,
    @SerializedName("auditorSections") val auditorSections: List<AuditorSectionOne>
)

data class UserOne(
    @SerializedName("id") val id: String,
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String,
    @SerializedName("email") val email: String,
    @SerializedName("photo_urls") val photoUrls: PhotoUrls // Ensure this class is correctly defined to match the expected structure
)

data class AuditorSectionOne(
    @SerializedName("id") val id: Int,
    @SerializedName("auditor_id") val auditorId: String,
    @SerializedName("auditor_main_table_id") val auditorMainTableId: String,
    @SerializedName("sort") val sort: Int,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("auditorSectionsLineItems") val auditorSectionsLineItems: List<AuditorSectionLineItemOne>
)

data class AuditorSectionLineItemOne(
    @SerializedName("id") val id: Int,
    @SerializedName("auditor_sections_id") val auditorSectionsId: String,
    @SerializedName("auditor_main_question_id") val auditorMainQuestionId: String,
    @SerializedName("sort") val sort: Int,
    @SerializedName("is_checked") val isChecked: Boolean,
    @SerializedName("value") val value: Double?, // Added nullable Int for "value"
    @SerializedName("notes") val notes: String?,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("auditor_sections_category_id") val auditorSectionsCategoryId: String? // Added field for auditor_sections_category_id
)
