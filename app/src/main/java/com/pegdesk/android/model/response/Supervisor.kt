package com.pegdesk.android.model.response

import com.pegdesk.android.database.entities.UserEntity
import com.pegdesk.android.model.retrofit.inner.fromEmbedded
import com.pegdesk.android.utils.capitalizeWords

data class Supervisor(
    val account_timezone: String?,
    val email: String?,
    val first_name: String?,
    val id: String,
    val last_name: String?,
    val photo_urls: PhotoUrls?=null
)
{
    fun fullName(): String {
        return "${first_name?.capitalizeWords()} $last_name"
    }

   fun toEntity(): UserEntity {
        return UserEntity(
            id,
            null,
            "active",
            null,
            last_name,
            null,
            first_name,
            email,
            account_timezone,
            null
        )
    }

}
/*fun SupervisorEntity.fromEntity() : Supervisor {
    return Supervisor(
        account_timezone?:"",
        email?:"",
        first_name?:"",
        null,
        last_name?:"",null)
}*/

fun UserEntity.fromEntityToSupervisor() :Supervisor{
    return Supervisor(
        account_timezone,
        email,
        first_name,
        user_id,
        last_name,
        null
        )
}
