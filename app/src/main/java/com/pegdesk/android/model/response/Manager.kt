package com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.database.entities.UserEntity
import com.pegdesk.android.model.retrofit.inner.*
import com.pegdesk.android.utils.capitalizeWords

data class Manager(
    @SerializedName("account_timezone")
    var account_timezone: String?=null,
    @SerializedName("email")
    var email: String?=null,
    @SerializedName("first_name")
    var first_name: String?=null,
    @SerializedName("id")
    var id: String?=null,
    @SerializedName("last_name")
    var last_name: String?=null,
    @SerializedName("photo_urls")
    var photo_urls: PhotoUrls?=null
) {
    fun fullName(): String {
        return "${first_name!!.capitalizeWords()} ${last_name}"
    }

    override fun equals(other: Any?): Boolean {
        other?.let {
            if (it is CommentAttributeItem && it.id != null && id != null) {
                return id.equals(it.id)
            }
        }
        return super.equals(other)
    }

    fun toEntity(): UserEntity {
        return UserEntity(
            id!!,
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
fun UserEntity.fromEntityToManager() : Manager {
    return Manager(
        account_timezone,
        email,
        first_name,
        user_id,
        last_name,null)
}


/*fun Manager.fromEntity(): Manager {
    return Manager(
        account_timezone,
        email,
        first_name,
        id,
        last_name,photo_urls)
}*/
