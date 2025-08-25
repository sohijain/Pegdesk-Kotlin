package com.pegdesk.android.repository.com.pegdesk.android.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity
data class BuildingProfileAccountEntity(
    @PrimaryKey
    val id: String,
    val email: String?,
    val name: String?,
    val first_name: String?,
    val last_name: String?,
    val photo_path: String?,
    val phone_number: String?,
    val active_status: String?,
    val contact2_FN: String?,
    val contact2_LN: String?,
    val contact2_email: String?,
    val contact2_phone: String?,
    val account_number: String?,
    val user_id: String?,
    val created_at: String?,
    val updated_at: String?,
    val region_id: String?,
    val company_id: String?,
    val last_ref: Int?,
    val token: String?,
    val timezone: String?,
    val timezone_config_id: String?,
    val mode: String?,
    val owner_user_id: String?

)