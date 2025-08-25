package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.database.entities.UserModeEntity


data class UserMode(

    @field:SerializedName("id")
    val id: String? = null,

    @field:SerializedName("mode")
    val mode: String? = null,

    @field:SerializedName("role")
    val role: String? = null,

    @field:SerializedName("last_name")
    val lastName: String? = null,

    @field:SerializedName("first_name")
    val firstName: String? = null,

    @field:SerializedName("email")
    val email: String? = null
) {
    fun toEntity(): UserModeEntity {
        return UserModeEntity(id!!, mode, role, lastName, firstName, email)
    }
}