package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.database.entities.InspectedByEntity

data class InspectedBy(

    @field:SerializedName("id")
    val id: String? = null,

    @field:SerializedName("first_name")
    val firstName: String? = null,

    @field:SerializedName("last_name")
    val lastName: String? = null,

    @field:SerializedName("role")
    val role: String? = null,

    @field:SerializedName("account_timezone")
    val accountTimezone: String? = null,

    @field:SerializedName("active_status")
    val activeStatus: String? = null,
) {
    fun fullName(): String {
        return "${firstName ?: ""} ${lastName ?: ""}"
    }

    fun toEntity():InspectedByEntity{
        return InspectedByEntity(id!!,firstName,lastName,role,accountTimezone,activeStatus)
    }
}

fun InspectedByEntity.fromEntity() : InspectedBy{
    return InspectedBy(id,first_name,last_name,role,account_timezone,active_status)
}