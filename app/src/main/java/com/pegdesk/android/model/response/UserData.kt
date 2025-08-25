package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.database.entities.UserEntity
import com.pegdesk.android.model.retrofit.inner.PhotoUrls

data class UserData(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("role")
    var role: String? = null,
    @SerializedName("email")
    var email: String? = null,
    @SerializedName("first_name")
    var first_name: String? = null,
    @SerializedName("last_name")
    var last_name: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null,
    @SerializedName("photo_urls")
    var photo_urls: PhotoUrls?
){
    fun toEntity():UserEntity{
        return UserEntity(id.toString(),

        null,

        active_status,

        role,

        last_name,

       null,

         first_name,

        email,

        null,
        //TODO - Passing in embedded photo urls is crashing. Fix this
        null)
    }

}

fun UserEntity.fromEntityToUserData() : UserData{
    return UserData(user_id.toInt(),role,email,first_name,last_name,active_status,null )
}
