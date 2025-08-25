package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.retrofit.inner.PhotoUrls
import com.pegdesk.android.model.retrofit.inner.fromEmbedded
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.CreatedByEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.RemaindersEntity

data class CreatedBy(
    @SerializedName("id"               ) var id              : String?    = null,
    @SerializedName("first_name"       ) var firstName       : String?    = null,
    @SerializedName("last_name"        ) var lastName        : String?    = null,
    @SerializedName("email"            ) var email           : String?    = null,
    @SerializedName("account_timezone" ) var accountTimezone : String?    = null,
    @SerializedName("photo_urls"       ) var photoUrls       : PhotoUrls? = null
)

{
    fun toEntity():CreatedByEntity{
        return CreatedByEntity(id?:"",firstName?:"",lastName?:"",email?:"",accountTimezone?:"",photoUrls?.toEmbedded())
    }

}
    fun CreatedByEntity.fromEntity(): CreatedBy {
       return  CreatedBy(id?:"", firstName?:"", lastName?:"", email?:"", accountTimeZone?:"",photo_urls?.fromEmbedded())

    }


