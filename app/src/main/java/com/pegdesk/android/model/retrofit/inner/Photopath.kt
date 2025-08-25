package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.PegDeskApp

data class Photopath(


    @field:SerializedName("photo_path")
    var photoPath: String? = null,

    @field:SerializedName("id")
    val id: String = PegDeskApp.getLocalID(),

    @field:SerializedName("photo_urls")
    val photoUrls: PhotoUrls? = null,

    ):java.io.Serializable