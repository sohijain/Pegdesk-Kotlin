package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.database.entities.UserEntity
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.PhotoUrls

data class UserListResponse(
    @SerializedName("data") var data: ArrayList<UserListData> = arrayListOf()
) : BaseResponse()

data class UserListData(

    @SerializedName("id") var id: String,
    @SerializedName("role") var role: String? = null,
    @SerializedName("email") var email: String? = null,
    @SerializedName("first_name") var firstName: String? = null,
    @SerializedName("last_name") var lastName: String? = null,
    @SerializedName("active_status") var activeStatus: String? = null,
    @SerializedName("created_at") var createdAt: String? = null,
    @SerializedName("updated_at") var updatedAt: String? = null,
    @SerializedName("photo_urls") var photoUrls: PhotoUrls? = null

) {
    fun toEntity(): UserEntity {
        return UserEntity(
            id,
            null,
            activeStatus,
            role,
            lastName,
            null,
            firstName,
            email,
            null,
            null
        )
    }

    fun fullName(): String {
        return "${firstName} ${lastName}"
    }

}

fun UserEntity.fromEntity(): UserListData {
    return UserListData(
        user_id,
        role,
        email,
        first_name,
        last_name,
        active_status,
        null,
        null
    )
}